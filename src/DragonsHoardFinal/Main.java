package DragonsHoardFinal;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.BiConsumer;

/** Dragon's Hoard: a common driver for the team's three sorts and Matthew's tests. */
public class Main {
    static final int[] SIZES = {100, 1_000, 5_000, 10_000};
    static final int WARMUPS = 3;
    static final int TRIALS = 5;

    enum Sort {
        SELECTION("Selection", SelectionSort::sort),
        INSERTION("Insertion", InsertionSort::sort),
        MERGE("Merge", MergeSort::sort);
        final String label;
        final BiConsumer<Treasure[], Comparator<Treasure>> method;
        Sort(String label, BiConsumer<Treasure[], Comparator<Treasure>> method) {
            this.label = label; this.method = method;
        }
        void run(Treasure[] items, Comparator<Treasure> order) { method.accept(items, order); }
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && !(args.length == 1 && args[0].equals("--check"))
                && !(args.length == 2 && args[0].equals("--out"))) {
            throw new IllegalArgumentException("Use Main, Main --check, or Main --out <new directory>");
        }
        System.out.println("Dragon's Hoard | value high to low; equal values by lower ID");
        Verification.handChecks();
        if (args.length == 1) return;

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path dir = args.length == 2 ? Paths.get(args[1]) : Paths.get("runs", stamp);
        Files.createDirectories(dir);
        Path rawPath = dir.resolve("trials.csv"), summaryPath = dir.resolve("summary.csv");
        Path details = dir.resolve("run_info.txt");
        if (Files.exists(rawPath) || Files.exists(summaryPath) || Files.exists(details)) {
            throw new IOException("Result files already exist. Choose a new output directory.");
        }
        int caseNumber = 0;
        try (BufferedWriter raw = newFile(rawPath); BufferedWriter summary = newFile(summaryPath)) {
            raw.write("size,arrangement,algorithm,trial,elapsed_ns,comparisons,validation\n");
            summary.write("size,arrangement,algorithm,measured_trials,mean_ms,median_ms,min_ms,max_ms,"
                    + "comparisons_per_sort,validation\n");
            for (int size : SIZES) {
                for (HoardData arrangement : HoardData.values()) {
                    measure(size, arrangement, caseNumber++, raw, summary);
                    System.out.printf(Locale.ROOT, "PASS %,6d | %-15s | 3 sorts x 5 timed trials%n",
                            size, arrangement.label);
                }
            }
        }
        int timed = caseNumber * Sort.values().length * TRIALS;
        try (BufferedWriter log = newFile(details)) {
            log.write("Finished: " + OffsetDateTime.now() + "\nJava: " + System.getProperty("java.runtime.version")
                    + "\nVM: " + System.getProperty("java.vm.name") + "\nOS: " + System.getProperty("os.name")
                    + " " + System.getProperty("os.arch") + "\n");
            log.write("One JVM; seed 42; sorting only, with System.nanoTime (elapsed wall time).\n"
                    + "Three warm-ups and five timed trials per algorithm per dataset.\n"
                    + "Separate untimed counting sorts on identical copies, one per timed trial.\n"
                    + "Fresh array before each clock starts. Validation after each sort.\n"
                    + "First algorithm rotated by trial and case. Times in summary are milliseconds.\n"
                    + "Validated: " + timed + " timed trials and " + timed + " counting repeats.\n");
        }
        System.out.println("Completed: " + timed + "/" + timed + " measured sorts passed; "
                + timed + "/" + timed + " separate counting runs passed.");
        System.out.println("Output directory: " + dir);
    }

    private static BufferedWriter newFile(Path path) throws IOException {
        return Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
    }

    private static void measure(int size, HoardData arrangement, int number, BufferedWriter raw,
                                BufferedWriter summary) throws IOException {
        Treasure[] base = arrangement.make(size);
        Verification reference = new Verification(base);
        Sort[] sorts = Sort.values();
        long[][] elapsed = new long[sorts.length][TRIALS];
        for (int r = 0; r < WARMUPS + TRIALS; r++) {
            for (int slot = 0; slot < sorts.length; slot++) {
                Sort sort = sorts[(number + r + slot) % sorts.length];
                Treasure[] copy = base.clone();
                if (r < WARMUPS) {
                    sort.run(copy, TreasureOrder.STANDARD);
                } else {
                    long start = System.nanoTime();
                    sort.run(copy, TreasureOrder.STANDARD);
                    long end = System.nanoTime();
                    elapsed[sort.ordinal()][r - WARMUPS] = end - start;
                }
                reference.check(copy);
            }
        }

        // Re-run the same sort and input to count comparisons without timing counter updates.
        for (Sort sort : sorts) {
            long previousCount = -1;
            long[] ns = elapsed[sort.ordinal()];
            for (int trial = 0; trial < TRIALS; trial++) {
                Treasure[] copy = base.clone();
                TreasureOrder.Counted counter = new TreasureOrder.Counted();
                sort.run(copy, counter);
                reference.check(copy);
                long count = counter.comparisons;
                if (trial > 0 && count != previousCount)
                    throw new AssertionError("Comparison count changed on identical input");
                if (sort == Sort.SELECTION && count != (long) size * (size - 1) / 2)
                    throw new AssertionError("Unexpected selection count");
                if (sort == Sort.INSERTION && arrangement == HoardData.DESCENDING && count != size - 1L)
                    throw new AssertionError("Unexpected count on already sorted input");
                raw.write(String.format(Locale.ROOT, "%d,%s,%s,%d,%d,%d,PASS%n", size,
                        arrangement.label, sort.label, trial + 1, ns[trial], count));
                previousCount = count;
            }
            long[] ordered = ns.clone();
            Arrays.sort(ordered);
            double mean = Arrays.stream(ns).average().getAsDouble() / 1_000_000.0;
            summary.write(String.format(Locale.ROOT, "%d,%s,%s,%d,%.6f,%.6f,%.6f,%.6f,%d,PASS%n",
                    size, arrangement.label, sort.label, TRIALS, mean,
                    ordered[TRIALS / 2] / 1_000_000.0, ordered[0] / 1_000_000.0,
                    ordered[TRIALS - 1] / 1_000_000.0, previousCount));
        }
    }
}


