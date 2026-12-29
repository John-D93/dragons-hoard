package DragonsHoardFinal;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

enum HoardData {
    RANDOM("Random"), ASCENDING("Ascending"), DESCENDING("Descending"),
    NEARLY_SORTED("Nearly sorted"), REPEATED("Repeated values");

    final String label;
    HoardData(String label) { this.label = label; }

    Treasure[] make(int size) {
        switch (this) {
            case ASCENDING: return TreasureGenerator.generateAscending(size);
            case DESCENDING: return TreasureGenerator.generateDescending(size);
            case RANDOM: return TreasureGenerator.generateTreasures(size);
            case NEARLY_SORTED: {
                Treasure[] items = TreasureGenerator.generateTreasures(size);
                // Keep the newest 1% at the end; at n=1000 this is exactly 990 + 10.
                int newItems = Math.max(1, size / 100);
                Arrays.sort(items, 0, Math.max(0, size - newItems), TreasureOrder.STANDARD);
                return items;
            }
            case REPEATED: {
                Treasure[] items = TreasureGenerator.generateTreasures(size);
                for (int i = 0; i < items.length; i++) {
                    Treasure t = items[i];
                    items[i] = new Treasure(t.getId(), t.getName(), 1 + (t.getValue() - 1) % 5);
                }
                // Shuffle so that retaining the original order cannot accidentally resolve ties.
                Collections.shuffle(Arrays.asList(items), new Random(42));
                return items;
            }
            default: throw new AssertionError(this);
        }
    }
}
