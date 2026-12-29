package DragonsHoardFinal;

// Team implementation: John DeFazio. Comparison rule shared for testing.
import java.util.Comparator;

public class InsertionSort {

    // Sorts treasures by descending value
    // Uses ascending ID to break ties
    public static void sort(Treasure[] treasures) {
        sort(treasures, TreasureOrder.STANDARD);
    }

    static void sort(Treasure[] treasures, Comparator<Treasure> order) {

        // Start at the second treasure
        for (int i = 1; i < treasures.length; i++) {

            // Temporarily save the treasure being sorted
            Treasure current = treasures[i];

            // Look at the position immediately before it
            int j = i - 1;

            // Shift treasures that should come after current
            while (j >= 0 && order.compare(treasures[j], current) > 0) {

                treasures[j + 1] = treasures[j];
                j--;
            }

            // Insert current into its correct position
            treasures[j + 1] = current;
        }
    }
}
