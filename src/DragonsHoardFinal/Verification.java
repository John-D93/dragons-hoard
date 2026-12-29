package DragonsHoardFinal;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Reference data for checking results, deliberately independent of TreasureOrder. */
final class Verification {
    private final Item[] expected;

    private static final class Item {
        final Treasure original;
        final int id, value;
        final String name;
        Item(Treasure t) {
            original = t; id = t.getId(); name = t.getName(); value = t.getValue();
        }
    }

    Verification(Treasure[] input) {
        expected = new Item[input.length];
        Set<Integer> ids = new HashSet<>();
        for (int i = 0; i < input.length; i++) {
            if (input[i] == null || !ids.add(input[i].getId())) {
                throw new IllegalArgumentException("Input has a missing treasure or duplicate ID");
            }
            expected[i] = new Item(input[i]);
        }
        // Build the answer from frozen fields instead of asking one of the three sorts.
        Arrays.sort(expected, Comparator.comparingInt((Item t) -> t.value).reversed()
                .thenComparingInt(t -> t.id));
    }

    void check(Treasure[] output) {
        if (output.length != expected.length) throw new AssertionError("Wrong output length");
        for (int i = 0; i < output.length; i++) {
            Treasure got = output[i];
            Item want = expected[i];
            if (got != want.original || got.getId() != want.id || got.getValue() != want.value
                    || !Objects.equals(got.getName(), want.name)) {
                throw new AssertionError("Unexpected or changed treasure at position " + i
                        + "; expected ID " + want.id);
            }
        }
    }

    private static Treasure t(int id, int value) { return new Treasure(id, "Item " + id, value); }

    private static void fixture(String label, Treasure[] input, int... expectedIds) {
        Verification reference = new Verification(input);
        for (Main.Sort sort : Main.Sort.values()) {
            Treasure[] copy = input.clone();
            sort.run(copy, TreasureOrder.STANDARD);
            reference.check(copy);
            if (copy.length != expectedIds.length) throw new AssertionError(label);
            for (int i = 0; i < copy.length; i++) {
                if (copy[i].getId() != expectedIds[i]) throw new AssertionError(label);
            }
        }
        System.out.println("PASS all 3 | " + label + " | output IDs: " + Arrays.toString(expectedIds));
    }

    static void handChecks() {
        fixture("empty", new Treasure[0]);
        fixture("one item", new Treasure[] {t(7, 20)}, 7);
        fixture("all equal values, IDs scrambled",
                new Treasure[] {t(4, 10), t(2, 10), t(3, 10), t(1, 10)}, 1, 2, 3, 4);
        fixture("mixed values; ties across halves", new Treasure[] {
                t(7, 1), t(9, 5), t(2, 5), t(5, 9), t(3, 1)}, 5, 2, 9, 3, 7);
        Treasure[] source = TreasureGenerator.generateTreasures(10_000);
        Treasure a = source[2], b = source[632];
        if (a.getId() != 3 || b.getId() != 633 || a.getValue() != 7503 || b.getValue() != 7503)
            throw new AssertionError("Seed-42 fixture no longer matches; check the generator");
        fixture("seed-42 tie: [633, 3] at value 7503", new Treasure[] {b, a}, 3, 633);
    }
}

