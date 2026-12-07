/**
 * An EarthBender is slow but tough.
 * Stats: the most health and defense, can raise armor to block the next hit.
 */
public class EarthBender extends Bender {

    private static final int STONE_FIST_COST = 10;
    private static final int ROCK_ARMOR_COST = 15;
    private static final int QUAKE_STOMP_COST = 30;

    public EarthBender(String name) {
        // name, element, maxHealth, maxChi, attack, defense
        super(name, Element.EARTH, 115, 70, 9, 8);
    }

    @Override
    public String[] getTechniqueNames() {
        return new String[] {
            "Stone Fist (" + STONE_FIST_COST + " chi)",
            "Rock Armor (" + ROCK_ARMOR_COST + " chi)",
            "Quake Stomp (" + QUAKE_STOMP_COST + " chi)"
        };
    }

    @Override
    public int[] getTechniqueCosts() {
        return new int[] { STONE_FIST_COST, ROCK_ARMOR_COST, QUAKE_STOMP_COST };
    }

    @Override
    public boolean useTechnique(int choice, Bender target) {
        switch (choice) {
            case 1:  return stoneFist(target);
            case 2:  return rockArmor();
            case 3:  return quakeStomp(target);
            default:
                log("That is not a valid technique.");
                return false;
        }
    }

    // ----- Signature techniques -----

    /** Launches a boulder shaped like a fist. */
    public boolean stoneFist(Bender target) {
        if (!spendChi(STONE_FIST_COST)) {
            return false;
        }
        log(getName() + " hurls a Stone Fist!");
        dealDamage(14, target);
        return true;
    }

    /** Covers the body in rock. Blocks 60% of the next hit. */
    public boolean rockArmor() {
        if (!spendChi(ROCK_ARMOR_COST)) {
            return false;
        }
        setGuard(60);
        log(getName() + " is covered in Rock Armor. The next hit will be weaker.");
        return true;
    }

    /** Shakes the ground. Big damage with a 40% chance to stun. */
    public boolean quakeStomp(Bender target) {
        if (!spendChi(QUAKE_STOMP_COST)) {
            return false;
        }
        log(getName() + " slams the ground with a Quake Stomp!");
        dealDamage(20, target);
        tryToStun(target, 40);
        return true;
    }
}
