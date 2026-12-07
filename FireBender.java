/**
 * A FireBender hits hard but has weak defense.
 * Stats: the highest attack and the lowest defense. The strongest move hurts the user too.
 */
public class FireBender extends Bender {

    private static final int FLAME_DART_COST = 10;
    private static final int BLAZING_ARC_COST = 20;
    private static final int INFERNO_BURST_COST = 35;

    /** Health the FireBender loses when using Inferno Burst. */
    private static final int INFERNO_RECOIL = 8;

    public FireBender(String name) {
        // name, element, maxHealth, maxChi, attack, defense
        super(name, Element.FIRE, 90, 80, 16, 5);
    }

    @Override
    public String[] getTechniqueNames() {
        return new String[] {
            "Flame Dart (" + FLAME_DART_COST + " chi)",
            "Blazing Arc (" + BLAZING_ARC_COST + " chi)",
            "Inferno Burst (" + INFERNO_BURST_COST + " chi, hurts you a little)"
        };
    }

    @Override
    public int[] getTechniqueCosts() {
        return new int[] { FLAME_DART_COST, BLAZING_ARC_COST, INFERNO_BURST_COST };
    }

    @Override
    public boolean useTechnique(int choice, Bender target) {
        switch (choice) {
            case 1:  return flameDart(target);
            case 2:  return blazingArc(target);
            case 3:  return infernoBurst(target);
            default:
                log("That is not a valid technique.");
                return false;
        }
    }

    // ----- Signature techniques -----

    /** A fast dart of fire. */
    public boolean flameDart(Bender target) {
        if (!spendChi(FLAME_DART_COST)) {
            return false;
        }
        log(getName() + " fires a Flame Dart!");
        dealDamage(12, target);
        return true;
    }

    /** A sweeping kick that leaves an arc of flame. */
    public boolean blazingArc(Bender target) {
        if (!spendChi(BLAZING_ARC_COST)) {
            return false;
        }
        log(getName() + " spins and kicks a Blazing Arc!");
        dealDamage(18, target);
        return true;
    }

    /** A huge explosion of fire. The most damage in the game, but it burns the user. */
    public boolean infernoBurst(Bender target) {
        if (!spendChi(INFERNO_BURST_COST)) {
            return false;
        }
        log(getName() + " unleashes an Inferno Burst!");
        dealDamage(28, target);
        // Only take recoil if the target is still standing, so both fighters
        // can never be knocked out by the same move (which made the winner wrong).
        if (target.isAlive()) {
            log(getName() + " is singed by the blast.");
            takeDamage(INFERNO_RECOIL);
        }
        return true;
    }
}
