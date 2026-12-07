import java.util.Random;
import java.util.function.Consumer;

/**
 * Bender is the ABSTRACT base class for every fighter in the game.
 *
 * "Abstract" means you can never write new Bender(...) directly. You must create
 * one of the subclasses (WaterBender, EarthBender, FireBender, AirBender).
 * This class holds everything ALL benders share, so the subclasses only need
 * to add what makes them different (their techniques).
 *
 * OOP ideas shown here:
 *  - Encapsulation: the fields are private, so other classes must use the
 *    public methods (getters, takeDamage, heal...) to read or change them.
 *  - Inheritance:   subclasses use "extends Bender" and get all of this code.
 *  - Polymorphism:  the battle code calls useTechnique() on a Bender variable,
 *    and Java runs the version written in the real subclass.
 */
public abstract class Bender {

    // One shared random number generator for the whole game.
    // "protected" lets subclasses use it too.
    protected static final Random RANDOM = new Random();

    /** How much chi every bender gets back when they meditate. */
    public static final int MEDITATE_CHI = 25;

    // ----- Private fields (encapsulation) -----
    private final String name;
    private final Element element;
    private final int maxHealth;
    private final int maxChi;
    private final int attack;
    private final int defense;

    private int health;
    private int chi;

    /** Percent of the NEXT hit that is blocked (0 = none, 100 = full dodge). */
    private int guardPercent;

    /** If true, this bender loses their next turn. */
    private boolean stunned;

    /** Optional listener that receives battle narration lines (used by the Swing GUI log). */
    private static Consumer<String> logListener;

    /**
     * Constructor. Subclasses call this with super(...) and pass in their own stats.
     */
    public Bender(String name, Element element, int maxHealth, int maxChi, int attack, int defense) {
        this.name = name;
        this.element = element;
        this.maxHealth = maxHealth;
        this.maxChi = maxChi;
        this.attack = attack;
        this.defense = defense;
        this.health = maxHealth; // everyone starts at full health
        this.chi = maxChi;       // and full chi
        this.guardPercent = 0;
        this.stunned = false;
    }

    // =====================================================================
    // ABSTRACT METHODS: every subclass MUST write its own version of these.
    // =====================================================================

    /** Returns the names (and chi costs) of this bender's techniques, for the menu. */
    public abstract String[] getTechniqueNames();

    /** Returns the chi cost of each technique, in the same order as the names. */
    public abstract int[] getTechniqueCosts();

    /**
     * Performs technique number "choice" (1, 2 or 3) against the target.
     * Returns true if the technique was used, or false if it could not be
     * (for example, not enough chi), so the player can pick again.
     */
    public abstract boolean useTechnique(int choice, Bender target);

    // =====================================================================
    // SHARED METHODS: all benders use these exactly as written.
    // =====================================================================

    /** Registers a listener for battle log messages (pass null to clear). */
    public static void setLogListener(Consumer<String> listener) {
        logListener = listener;
    }

    /** Prints a message to the console and forwards it to the GUI battle log if attached. */
    protected static void log(String message) {
        System.out.println(message);
        if (logListener != null) {
            logListener.accept(message);
        }
    }

    /** Rest for a turn to recover chi. Every bender can do this. */
    public void meditate() {
        restoreChi(MEDITATE_CHI);
        log(name + " meditates and recovers " + MEDITATE_CHI + " chi.");
    }

    /**
     * Tries to pay the chi cost of a technique.
     * Returns true and subtracts the chi if there is enough, otherwise false.
     */
    protected boolean spendChi(int cost) {
        if (chi < cost) {
            log(name + " does not have enough chi! (needs " + cost + ", has " + chi + ")");
            return false;
        }
        chi -= cost;
        return true;
    }

    /**
     * Works out how much damage an attack of the given power does to the target,
     * then applies it. Returns the damage that was actually dealt.
     *
     * Formula: power + my attack - their defense, plus a small random roll,
     * times the element multiplier (1.25 if my element is strong against theirs). Always at least 1.
     */
    protected int dealDamage(int power, Bender target) {
        int damage = power + attack - target.getDefense();
        damage += RANDOM.nextInt(5); // random 0 to 4 so fights are not identical

        double multiplier = element.multiplierAgainst(target.getElement());
        if (multiplier > 1.0) {
            damage = (int) Math.round(damage * multiplier);
            log("It's super effective! " + element + " beats " + target.getElement() + ".");
        }

        if (damage < 1) {
            damage = 1;
        }
        return target.takeDamage(damage);
    }

    /**
     * Lowers health, after applying any guard this bender put up.
     * Returns the damage actually taken. Health never goes below 0.
     */
    public int takeDamage(int amount) {
        if (guardPercent > 0) {
            int blocked = amount * guardPercent / 100;
            amount -= blocked;
            if (guardPercent >= 100) {
                log(name + " dodges the attack completely!");
            } else {
                log(name + "'s guard blocks " + blocked + " damage.");
            }
            guardPercent = 0; // a guard only lasts for one hit
        }

        health -= amount;
        if (health < 0) {
            health = 0;
        }
        if (amount > 0) {
            log(name + " takes " + amount + " damage.");
        }
        return amount;
    }

    /** Raises health, but never above maxHealth. */
    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    /** Raises chi, but never above maxChi. */
    public void restoreChi(int amount) {
        chi = Math.min(maxChi, chi + amount);
    }

    /** Sets up a guard that blocks a percent of the next hit. */
    protected void setGuard(int percent) {
        guardPercent = percent;
    }

    /** Tries to stun the target. chancePercent is 0 to 100. */
    protected void tryToStun(Bender target, int chancePercent) {
        if (target.isAlive() && RANDOM.nextInt(100) < chancePercent) {
            target.setStunned(true);
            log(target.getName() + " is stunned and will lose their next turn!");
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    // ----- Getters and setters (the "doors" into the private fields) -----

    public String getName()     { return name; }
    public Element getElement() { return element; }
    public int getHealth()      { return health; }
    public int getMaxHealth()   { return maxHealth; }
    public int getChi()         { return chi; }
    public int getMaxChi()      { return maxChi; }
    public int getAttack()      { return attack; }
    public int getDefense()     { return defense; }
    public int getGuardPercent(){ return guardPercent; }
    public boolean isStunned()  { return stunned; }

    public void setStunned(boolean stunned) {
        this.stunned = stunned;
    }

    /** A one-line status, e.g. "Mira the WATER bender | HP 90/100 | Chi 40/80". */
    @Override
    public String toString() {
        return name + " the " + element + " bender | HP " + health + "/" + maxHealth
                + " | Chi " + chi + "/" + maxChi;
    }
}
