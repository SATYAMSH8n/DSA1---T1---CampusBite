import java.util.Arrays;
import java.util.Random;

/**
 * M4 Demo & Benchmark: Lunch-rush analysis across multiple window sizes.
 *
 * Usage:
 *   java Main          runs the sample canteen lunch-rush analysis
 *   java Main --bench  runs performance benchmarks comparing BruteForce vs Efficient
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--bench".equals(args[0])) {
            runBenchmark();
            return;
        }

        // Time values are minutes after 8:00 AM; the interval end is exclusive.
        // Example: 270 min after 8:00 AM = 12:30 PM.
        int[] orderTimes = {
            15, 22, 45, 110, 112, 115,
            265, 268, 270, 271, 272, 274, 277, 280, 282, 290, 295,
            390, 395, 400
        };
        Arrays.sort(orderTimes);

        int[] windowSizes = {5, 10, 15, 30, 60};

        System.out.println("M4 - CampusBite Lunch Rush Analysis (Sliding Window)");
        System.out.println("Orders: " + orderTimes.length + " | Interval convention: [start, start + window)");
        System.out.println();

        for (int window : windowSizes) {
            BruteForce.Result slow = BruteForce.busiestWindow(orderTimes, window);
            Efficient.Result fast = Efficient.busiestWindow(orderTimes, window);
            boolean match = slow.startMinute == fast.startMinute
                    && slow.endMinute == fast.endMinute
                    && slow.orderCount == fast.orderCount;
            System.out.printf("Window %2d min -> [%3d, %3d) (%s to %s) | Orders: %2d | Match: %s%n",
                    window,
                    fast.startMinute,
                    fast.endMinute,
                    clock(fast.startMinute),
                    clock(fast.endMinute),
                    fast.orderCount,
                    match);
        }

        System.out.println();
        System.out.println("Tip: run 'java Main --bench' to compare runtime on large inputs.");
    }

    private static void runBenchmark() {
        int[] sizes = {5_000, 15_000, 30_000};
        int windowMinutes = 15;
        Random rng = new Random(12345);

        System.out.println("M4 Benchmark (window = " + windowMinutes + " minutes)");
        System.out.println("n        | BruteForce (ms) | Efficient (ms) | Max Orders | Speedup");
        System.out.println("---------+-----------------+----------------+------------+--------");

        for (int n : sizes) {
            int[] times = new int[n];
            for (int i = 0; i < n; i++) {
                times[i] = rng.nextInt(720); // 12-hour canteen day (0..719 minutes)
            }
            Arrays.sort(times);

            // Warm-up for JIT compilation
            BruteForce.Result wSlow = BruteForce.busiestWindow(Arrays.copyOf(times, Math.min(n, 1_000)), windowMinutes);
            Efficient.Result wFast = Efficient.busiestWindow(times, windowMinutes);
            if (wSlow.orderCount < 0 || wFast.orderCount < 0) {
                throw new AssertionError("Invalid warm-up result");
            }

            long t0 = System.nanoTime();
            BruteForce.Result slow = BruteForce.busiestWindow(times, windowMinutes);
            long t1 = System.nanoTime();
            Efficient.Result fast = Efficient.busiestWindow(times, windowMinutes);
            long t2 = System.nanoTime();

            if (slow.startMinute != fast.startMinute || slow.orderCount != fast.orderCount) {
                throw new AssertionError("Benchmark result mismatch!");
            }

            double bruteMs = (t1 - t0) / 1_000_000.0;
            double effMs = (t2 - t1) / 1_000_000.0;
            double speedup = effMs > 0 ? bruteMs / effMs : Double.POSITIVE_INFINITY;

            System.out.printf("%-8d | %15.2f | %14.2f | %10d | %6.1fx%n",
                    n, bruteMs, effMs, fast.orderCount, speedup);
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
