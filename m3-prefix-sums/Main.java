import java.util.Arrays;
import java.util.Random;

/**
 * M3 Demo & Benchmark: Revenue analysis using inclusive time-range queries.
 *
 * Usage:
 *   java Main          runs the sample canteen revenue analysis
 *   java Main --bench  runs performance benchmarks comparing BruteForce vs Efficient
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--bench".equals(args[0])) {
            runBenchmark();
            return;
        }

        // Time is measured in minutes after 8:00 AM; amounts are in integer rupees.
        int[] times = {5, 10, 10, 20, 25, 30, 240, 245, 250, 255, 260, 270};
        int[] amounts = {20, 40, 15, 60, 25, 50, 120, 80, 150, 95, 110, 65};
        int[][] queries = {
            {10, 25},   // morning rush sample
            {10, 10},   // single minute with duplicate orders
            {31, 239},  // quiet gap between morning and lunch
            {240, 270}, // lunch window
            {0, 300}    // full period
        };

        Efficient revenue = new Efficient(times, amounts);

        System.out.println("M3 - CampusBite Revenue Analysis (Prefix Sums)");
        System.out.println("Orders: " + times.length);
        System.out.println();

        for (int[] q : queries) {
            int start = q[0];
            int end = q[1];
            long brute = BruteForce.revenueBetween(times, amounts, start, end);
            long fast = revenue.revenueBetween(start, end);
            System.out.printf("[%3d, %3d] (%s to %s) -> BruteForce: Rs. %d | Efficient: Rs. %d | Match: %s%n",
                    start, end, clock(start), clock(end), brute, fast, brute == fast);
        }

        System.out.println();
        System.out.println("Tip: run 'java Main --bench' to compare runtime on large inputs.");
    }

    private static void runBenchmark() {
        int[] sizes = {10_000, 50_000, 100_000};
        int queryCount = 5_000;
        Random rng = new Random(12345);

        System.out.println("M3 Benchmark (q = " + queryCount + " inclusive queries per dataset)");
        System.out.println("n        | BruteForce (ms) | Efficient Build (ms) | Efficient Queries (ms) | Efficient Total (ms) | Speedup");
        System.out.println("---------+-----------------+----------------------+------------------------+----------------------+--------");

        for (int n : sizes) {
            int[] times = new int[n];
            int[] amounts = new int[n];
            for (int i = 0; i < n; i++) {
                times[i] = rng.nextInt(720); // 12-hour canteen day (0..719 minutes)
                amounts[i] = 10 + rng.nextInt(241); // Rs. 10..250
            }
            Arrays.sort(times);

            int[][] queries = new int[queryCount][2];
            for (int q = 0; q < queryCount; q++) {
                int a = rng.nextInt(720);
                int b = rng.nextInt(720);
                queries[q][0] = Math.min(a, b);
                queries[q][1] = Math.max(a, b);
            }

            // Warm-up for JIT compilation
            long warm = 0L;
            Efficient warmEff = new Efficient(times, amounts);
            for (int i = 0; i < 100; i++) {
                warm += BruteForce.revenueBetween(times, amounts, queries[i][0], queries[i][1]);
                warm += warmEff.revenueBetween(queries[i][0], queries[i][1]);
            }

            long t0 = System.nanoTime();
            long bruteChecksum = 0L;
            for (int[] q : queries) {
                bruteChecksum += BruteForce.revenueBetween(times, amounts, q[0], q[1]);
            }
            long t1 = System.nanoTime();

            Efficient eff = new Efficient(times, amounts);
            long t2 = System.nanoTime();

            long fastChecksum = 0L;
            for (int[] q : queries) {
                fastChecksum += eff.revenueBetween(q[0], q[1]);
            }
            long t3 = System.nanoTime();

            if (bruteChecksum != fastChecksum || warm < 0) {
                throw new AssertionError("Benchmark checksum mismatch!");
            }

            double bruteMs = (t1 - t0) / 1_000_000.0;
            double buildMs = (t2 - t1) / 1_000_000.0;
            double queryMs = (t3 - t2) / 1_000_000.0;
            double totalMs = buildMs + queryMs;
            double speedup = totalMs > 0 ? bruteMs / totalMs : Double.POSITIVE_INFINITY;

            System.out.printf("%-8d | %15.2f | %20.2f | %22.2f | %20.2f | %6.1fx%n",
                    n, bruteMs, buildMs, queryMs, totalMs, speedup);
        }
    }

    private static String clock(int minutesAfterEight) {
        int total = 8 * 60 + minutesAfterEight;
        int hour24 = (total / 60) % 24;
        int minute = total % 60;
        String suffix = hour24 >= 12 ? "PM" : "AM";
        int hour12 = hour24 % 12;
        if (hour12 == 0) {
            hour12 = 12;
        }
        return String.format("%02d:%02d %s", hour12, minute, suffix);
    }
}
