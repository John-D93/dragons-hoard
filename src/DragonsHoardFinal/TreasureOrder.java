package DragonsHoardFinal;

import java.util.Comparator;

/** A negative result means that left belongs earlier in the hoard. */
final class TreasureOrder {
    private TreasureOrder() { }

    static final Comparator<Treasure> STANDARD = TreasureOrder::compare;

    private static int compare(Treasure left, Treasure right) {
        int byValue = Integer.compare(right.getValue(), left.getValue());
        return byValue != 0 ? byValue : Integer.compare(left.getId(), right.getId());
    }

    // Used in separate counting runs. Checking the IDs still counts as one call.
    static final class Counted implements Comparator<Treasure> {
        long comparisons;
        @Override public int compare(Treasure left, Treasure right) {
            comparisons++;
            return STANDARD.compare(left, right);
        }
    }
}

