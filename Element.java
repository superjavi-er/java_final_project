/**
 * The four elements a bender can control.
 *
 * An enum is a special class with a fixed list of values. Using it instead of
 * plain Strings means Java catches typos like "Fier" at compile time.
 */
public enum Element {
    WATER, EARTH, FIRE, AIR;

    /**
     * Returns true if this element is strong against the other element.
     * The cycle is: Water beats Fire, Fire beats Air, Air beats Earth, Earth beats Water.
     */
    public boolean isStrongAgainst(Element other) {
        switch (this) {
            case WATER: return other == FIRE;
            case FIRE:  return other == AIR;
            case AIR:   return other == EARTH;
            case EARTH: return other == WATER;
            default:    return false;
        }
    }

    /**
     * Returns the damage multiplier when this element attacks the defender:
     * 1.25 if this element is strong against it, otherwise 1.0.
     */
    public double multiplierAgainst(Element defender) {
        if (isStrongAgainst(defender)) {
            return 1.25;
        }
        return 1.0;
    }
}
