package DragonsHoardFinal;

import java.util.Comparator;

/** Cody Shaw's split-and-merge design, integrated with the shared ordering rule. */
public class MergeSort {
    public static void sort(Treasure[] treasures) {
        sort(treasures, TreasureOrder.STANDARD);
    }

    static void sort(Treasure[] treasures, Comparator<Treasure> order) {
        sortRange(treasures, 0, treasures.length - 1, order);
    }

    private static void sortRange(Treasure[] items, int left, int right, Comparator<Treasure> order) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        sortRange(items, left, mid, order);
        sortRange(items, mid + 1, right, order);
        merge(items, left, mid, right, order);
    }

    private static void merge(Treasure[] items, int left, int mid, int right, Comparator<Treasure> order) {
        // Move the entire treasure reference so the ID, name, and value stay together.
        Treasure[] a = new Treasure[mid - left + 1];
        Treasure[] b = new Treasure[right - mid];
        System.arraycopy(items, left, a, 0, a.length);
        System.arraycopy(items, mid + 1, b, 0, b.length);
        int i = 0, j = 0, k = left;
        while (i < a.length && j < b.length) {
            // Write one item and advance only the side we chose.
            if (order.compare(a[i], b[j]) <= 0) {
                items[k++] = a[i++];
            } else {
                items[k++] = b[j++];
            }
        }
        while (i < a.length) items[k++] = a[i++];
        while (j < b.length) items[k++] = b[j++];
    }
}
