/**
 * An AirBender is quick and hard to hit.
 * Stats: the most chi and cheap moves, and a shield that dodges the next hit completely.
 */
public class AirBender extends Bender {

    private static final int GUST_PALM_COST = 8;
    private static final int WIND_SHIELD_COST = 18;
    private static final int CYCLONE_SPIN_COST = 25;

    public AirBender(String name) {
        // name, element, maxHealth, maxChi, attack, defense
        super(name, Element.AIR, 100, 100, 10, 6);
    }

    @Override
    public String[] getTechniqueNames() {
        return new String[] {
            "Gust Palm (" + GUST_PALM_COST + " chi)",
            "Wind Shield (" + WIND_SHIELD_COST + " chi)",
            "Cyclone Spin (" + CYCLONE_SPIN_COST + " chi)"
        };
    }

    @Override
    public int[] getTechniqueCosts() {
        return new int[] { GUST_PALM_COST, WIND_SHIELD_COST, CYCLONE_SPIN_COST };
    }

    @Override
    public boolean useTechnique(int choice, Bender target) {
        switch (choice) {
            case 1:  return gustPalm(target);
            case 2:  return windShield();
            case 3:  return cycloneSpin(target);
            default:
                log("That is not a valid technique.");
                return false;
        }
    }

    // ----- Signature techniques -----

    /** A burst of air from an open palm. The cheapest attack in the game. */
    public boolean gustPalm(Bender target) {
        if (!spendChi(GUST_PALM_COST)) {
            return false;
        }
        log(getName() + " pushes a Gust Palm!");
        dealDamage(11, target);
        return true;
    }

    /** Spins air into a barrier. Dodges the next hit completely. */
    public boolean windShield() {
        if (!spendChi(WIND_SHIELD_COST)) {
            return false;
        }
        setGuard(100);
        log(getName() + " surrounds themself with a Wind Shield.");
        return true;
    }

    /** Becomes a small tornado. Good damage, 30% chance to stun, and recovers a little chi. */
    public boolean cycloneSpin(Bender target) {
        if (!spendChi(CYCLONE_SPIN_COST)) {
            return false;
        }
        log(getName() + " whirls into a Cyclone Spin!");
        dealDamage(16, target);
        tryToStun(target, 30);
        restoreChi(5);
        return true;
    }
}
