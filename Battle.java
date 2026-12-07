import java.util.Random;
import java.util.Scanner;

/**
 * Battle runs one fight between two benders, turn by turn.
 *
 * On each turn the current bender:
 *   1. regains a little chi (CHI_PER_TURN),
 *   2. skips the turn if stunned,
 *   3. otherwise picks a technique or meditates
 *      (a human types a number, the computer decides on its own).
 * The fight ends when one bender's health reaches 0.
 *
 * Damage, element advantage and the technique narration all happen inside
 * the Bender classes. This class only decides WHO acts and WHAT they choose.
 */
public class Battle {

    /** Chi every bender gets back at the start of their turn. GUESS: 5 felt fair. */
    public static final int CHI_PER_TURN = 5;

    private final Bender player1;
    private final Bender player2;
    private final boolean player2IsComputer;
    private final Scanner input;
    private final Random random = new Random();

    // Turn state used when the GUI advances the battle one step at a time.
    private Bender attacker;
    private Bender defender;
    private int round;

    /** Console-mode constructor (reads human choices from Scanner). */
    public Battle(Bender player1, Bender player2, boolean player2IsComputer, Scanner input) {
        this.player1 = player1;
        this.player2 = player2;
        this.player2IsComputer = player2IsComputer;
        this.input = input;
        this.attacker = player1;
        this.defender = player2;
        this.round = 1;
    }

    /** GUI-mode constructor (the Swing panels handle player input). */
    public Battle(Bender player1, Bender player2, boolean player2IsComputer) {
        this(player1, player2, player2IsComputer, null);
    }

    /**
     * Starts the current bender's turn by restoring CHI_PER_TURN chi.
     * Returns true if the bender can act, or false if they are stunned and lose this turn.
     */
    public boolean beginTurn() {
        attacker.restoreChi(CHI_PER_TURN);
        Bender.log("--- Round " + round + ": " + attacker.getName() + "'s turn (+" + CHI_PER_TURN + " chi) ---");

        if (attacker.isStunned()) {
            Bender.log(attacker.getName() + " is stunned and can't move this turn!");
            attacker.setStunned(false);
            return false;
        }
        return true;
    }

    /** Runs technique choice (1..3) for the active bender against the defender. */
    public boolean performTechnique(int choice) {
        return attacker.useTechnique(choice, defender);
    }

    /** Lets the active bender meditate to recover chi. */
    public void performMeditate() {
        attacker.meditate();
    }

    /** Advances to the other bender's turn, incrementing the round when Player 1 is up again. */
    public void endTurn() {
        Bender temp = attacker;
        attacker = defender;
        defender = temp;
        if (attacker == player1) {
            round++;
        }
    }

    /**
     * Picks the computer's move using getTechniqueCosts():
     * returns 0 to meditate, or 1..3 for the chosen technique.
     */
    public int chooseComputerMove() {
        int[] costs = attacker.getTechniqueCosts();

        int best = -1;       // index of the priciest affordable technique
        int affordable = 0;  // how many techniques the computer can pay for
        for (int i = 0; i < costs.length; i++) {
            if (costs[i] <= attacker.getChi()) {
                affordable++;
                if (best == -1 || costs[i] > costs[best]) {
                    best = i;
                }
            }
        }

        if (best == -1) {
            return 0; // meditate
        }

        int choice = best;
        if (random.nextInt(100) < 30) {
            // Pick the n-th affordable technique, where n is random.
            int n = random.nextInt(affordable);
            for (int i = 0; i < costs.length; i++) {
                if (costs[i] <= attacker.getChi()) {
                    if (n == 0) {
                        choice = i;
                        break;
                    }
                    n--;
                }
            }
        }
        return choice + 1; // techniques are 1-based
    }

    // ----- Getters for the GUI -----

    public Bender getPlayer1()         { return player1; }
    public Bender getPlayer2()         { return player2; }
    public Bender getAttacker()        { return attacker; }
    public Bender getDefender()        { return defender; }
    public int getRound()              { return round; }
    public boolean isPlayer2Computer() { return player2IsComputer; }
    public boolean isComputerTurn()    { return player2IsComputer && attacker == player2; }
    public boolean isBattleOver()      { return !player1.isAlive() || !player2.isAlive(); }

    public Bender getWinner() {
        if (!isBattleOver()) {
            return null;
        }
        return player1.isAlive() ? player1 : player2;
    }

    /** Runs the whole fight in console mode and returns the winner. */
    public Bender start() {
        attacker = player1;
        defender = player2;
        round = 1;

        System.out.println("\n=== " + player1.getName() + " (" + player1.getElement() + ") vs "
                + player2.getName() + " (" + player2.getElement() + ") ===");

        // Keep taking turns until someone is knocked out.
        while (!isBattleOver()) {
            System.out.println();
            boolean canAct = beginTurn();
            printStatus();

            if (canAct) {
                if (isComputerTurn()) {
                    computerTurn(attacker, defender);
                } else {
                    humanTurn(attacker, defender);
                }
            }

            endTurn();
        }

        Bender winner = getWinner();
        System.out.println("\n*** " + winner.getName() + " wins the battle! ***");
        return winner;
    }

    /** Shows the menu and keeps asking until the player makes a move that works. */
    private void humanTurn(Bender bender, Bender target) {
        String[] techniques = bender.getTechniqueNames();

        System.out.println("Choose your move:");
        for (int i = 0; i < techniques.length; i++) {
            System.out.println("  " + (i + 1) + ") " + techniques[i]);
        }
        System.out.println("  " + (techniques.length + 1) + ") Meditate (+" + Bender.MEDITATE_CHI + " chi)");

        while (true) {
            int pick = readNumber(1, techniques.length + 1);

            if (pick == techniques.length + 1) {
                bender.meditate();
                return;
            }
            // useTechnique returns false (and prints why) if there isn't enough chi.
            if (bender.useTechnique(pick, target)) {
                return;
            }
            System.out.println("Pick another move.");
        }
    }

    /**
     * Simple computer opponent:
     *  - If it can't afford any technique, it meditates.
     *  - Otherwise it usually (70%) uses the most expensive technique it can afford,
     *    since stronger moves cost more chi, and sometimes (30%) a random affordable one.
     * GUESS: those percentages are easy to tweak.
     */
    private void computerTurn(Bender computer, Bender target) {
        int move = chooseComputerMove();
        if (move == 0) {
            computer.meditate();
        } else {
            computer.useTechnique(move, target);
        }
    }

    /** Reads a whole number between min and max, asking again on bad input. */
    private int readNumber(int min, int max) {
        while (true) {
            System.out.print("> ");
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // not a number, fall through to the message
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    private void printStatus() {
        System.out.println(player1);   // uses Bender.toString()
        System.out.println(player2);
    }
}
