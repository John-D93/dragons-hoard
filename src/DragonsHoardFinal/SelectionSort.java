package DragonsHoardFinal;

// Team implementation: Chelsea Greenway. Comparison rule shared for testing.
import java.util.Comparator;

public class SelectionSort {

    // Sorts treasures by descending value
    // Uses ascending ID to break ties
    public static void sort(Treasure[] treasures) {
        sort(treasures, TreasureOrder.STANDARD);
    }

    static void sort(Treasure[] treasures, Comparator<Treasure> order) {

        // Move through the array one position at a time
        for (int i = 0; i < treasures.length - 1; i++) {

            // Assume the first unsorted treasure belongs next
            int bestIndex = i;

            // Search the remaining unsorted treasures
            for (int j = i + 1; j < treasures.length; j++) {

                // Select the higher value or the lower ID if values match
                if (order.compare(treasures[j], treasures[bestIndex]) < 0) {

                    bestIndex = j;
                }
            }

            // Swap the entire Treasure objects if needed
            if (bestIndex != i) {
                Treasure temp = treasures[i];
                treasures[i] = treasures[bestIndex];
                treasures[bestIndex] = temp;
            }
        }
    }
}
