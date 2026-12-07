/**
 * A WaterBender is flexible and can heal.
 * Stats: balanced health and attack, the only bender that can restore health.
 *
 * "extends Bender" means WaterBender inherits every field and method of Bender.
 */
public class WaterBender extends Bender {

    // Chi cost of each technique. "static final" means a constant shared by all WaterBenders.
    private static final int WATER_WHIP_COST = 10;
    private static final int FROST_GRIP_COST = 20;
    private static final int HEALING_TIDE_COST = 25;

    public WaterBender(String name) {
        // super(...) calls the Bender constructor: name, element, maxHealth, maxChi, attack, defense
        super(name, Element.WATER, 100, 90, 10, 7);
    }

    @Override
    public String[] getTechniqueNames() {
        return new String[] {
            "Water Whip (" + WATER_WHIP_COST + " chi)",
            "Frost Grip (" + FROST_GRIP_COST + " chi)",
            "Healing Tide (" + HEALING_TIDE_COST + " chi)"
        };
    }

    @Override
    public int[] getTechniqueCosts() {
        return new int[] { WATER_WHIP_COST, FROST_GRIP_COST, HEALING_TIDE_COST };
    }

    /** Picks the technique method that matches the menu number. */
    @Override
    public boolean useTechnique(int choice, Bender target) {
        switch (choice) {
            case 1:  return waterWhip(target);
            case 2:  return frostGrip(target);
            case 3:  return healingTide();
            default:
                log("That is not a valid technique.");
                return false;
        }
    }

    // ----- Signature techniques -----

    /** A quick lash of water. Cheap and reliable. */
    public boolean waterWhip(Bender target) {
        if (!spendChi(WATER_WHIP_COST)) {
            return false;
        }
        log(getName() + " lashes out with a Water Whip!");
        dealDamage(12, target);
        return true;
    }

    /** Freezes water around the target. Medium damage with a 35% chance to stun. */
    public boolean frostGrip(Bender target) {
        if (!spendChi(FROST_GRIP_COST)) {
            return false;
        }
        log(getName() + " freezes the ground around " + target.getName() + " with Frost Grip!");
        dealDamage(15, target);
        tryToStun(target, 35);
        return true;
    }

    /** Wraps water around the body to heal 25 health. */
    public boolean healingTide() {
        if (!spendChi(HEALING_TIDE_COST)) {
            return false;
        }
        int before = getHealth();
        heal(25);
        log(getName() + " glows with a Healing Tide and recovers "
                + (getHealth() - before) + " health.");
        return true;
    }
}
