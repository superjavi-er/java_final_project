import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * Entry point for Elemental Benders.
 * By default this launches the 2D Java Swing GUI (GameWindow).
 * Pass "--console" as a command-line argument to play the original text mode.
 *
 * Compile and run from this folder:
 *   javac *.java
 *   java Main
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            runConsoleMode();
            return;
        }

        // Launch the Swing GUI safely on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.setVisible(true);
        });
    }

    /** Runs the original console version of the game. */
    private static void runConsoleMode() {
        // One Scanner for the whole program (closing and reopening System.in causes bugs).
        Scanner input = new Scanner(System.in);

        System.out.println("=====================================");
        System.out.println("      ELEMENTAL BENDING BATTLE");
        System.out.println("=====================================");

        boolean playAgain = true;
        while (playAgain) {
            System.out.println("\n1) Player vs Computer");
            System.out.println("2) Player vs Player");
            int mode = readChoice(input, 1, 2);
            boolean vsAI = (mode == 1);

            Bender p1 = chooseBender(input, "Player 1", false);
            Bender p2 = chooseBender(input, vsAI ? "Computer" : "Player 2", vsAI);

            Battle battle = new Battle(p1, p2, vsAI, input);
            battle.start();

            System.out.println("\nPlay again? (y/n)");
            System.out.print("> ");
            playAgain = input.nextLine().trim().toLowerCase().startsWith("y");
        }

        System.out.println("Thanks for playing!");
        input.close();
    }

    /** Asks which element to bend and builds the matching Bender subclass. */
    private static Bender chooseBender(Scanner input, String who, boolean isComputer) {
        int pick;
        String name;
        if (!isComputer) {
            System.out.println("\n" + who + ", choose your bender:");
            System.out.println("1) Waterbender");
            System.out.println("2) Earthbender");
            System.out.println("3) Firebender");
            System.out.println("4) Airbender");
        }
        if (isComputer) {
            pick = (int) (Math.random() * 4) + 1; // computer picks at random
            name = "Computer";
        } else {
            pick = readChoice(input, 1, 4);
            System.out.print("Name your bender: ");
            name = input.nextLine().trim();
            if (name.isEmpty()) {
                name = who;
            }
        }

        // Polymorphism: each case creates a different subclass,
        // but we store it in a Bender variable.
        Bender bender;
        switch (pick) {
            case 1:  bender = new WaterBender(name); break;
            case 2:  bender = new EarthBender(name); break;
            case 3:  bender = new FireBender(name);  break;
            default: bender = new AirBender(name);   break;
        }
        System.out.println(name + " is a " + bender.getElement() + " bender.");
        return bender;
    }

    /** Reads a whole number between min and max, asking again on bad input. */
    private static int readChoice(Scanner input, int min, int max) {
        while (true) {
            System.out.print("> ");
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
