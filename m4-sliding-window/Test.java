import java.util.Arrays;
import java.util.Random;

/**
 * M4 Test Suite: verifies BruteForce and Efficient sliding-window implementations
 * across multiple window sizes, edge cases, validation checks, and randomized
 * differential tests.
 */
public class Test {

    private static int passed = 0;
    private static int failed = 0;

    private static void checkBoth(String name, int[] times, int window,
                                  int expectedStart, int expectedCount) {
        BruteForce.Result slow = BruteForce.busiestWindow(times, window);
        Efficient.Result fast = Efficient.busiestWindow(times, window);
        int expectedEnd = expectedStart + window;
        boolean ok = slow.startMinute == expectedStart
                && slow.endMinute == expectedEnd
                && slow.orderCount == expectedCount
                && fast.startMinute == expectedStart
                && fast.endMinute == expectedEnd
                && fast.orderCount == expectedCount;
        if (ok) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name
                    + " (expected start=" + expectedStart + ", end=" + expectedEnd + ", count=" + expectedCount
                    + " | brute=" + slow + " | efficient=" + fast + ")");
        }
    }

    private static void checkTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void checkThrows(String name, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL: " + name + " (expected IllegalArgumentException)");
        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASS: " + name);
        }
    }

    public static void main(String[] args) {
        int[] times = {1, 3, 4, 12, 13, 14, 25};

        // Different window sizes on the same dataset
        checkBoth("window=1 (all distinct)", times, 1, 1, 1);
        checkBoth("window=3", times, 3, 12, 3); // [12, 15) holds 12, 13, 14
        checkBoth("window=5 (tie picks earliest)", times, 5, 1, 3); // [1,6) and [12,17) both have 3
        checkBoth("window=12", times, 12, 3, 5); // [3,15) holds 3,4,12,13,14
        checkBoth("window=15", times, 15, 1, 6); // [1,16) holds 1,3,4,12,13,14
        checkBoth("window=30 (all orders fit)", times, 30, 1, 7);

        // Boundary and edge cases
        checkBoth("empty input", new int[0], 10, 0, 0);
        checkBoth("single order", new int[]{8}, 5, 8, 1);
        checkBoth("half-open boundary excluded", new int[]{0, 5}, 5, 0, 1);
        checkBoth("all orders fit exactly", new int[]{2, 3, 4, 5}, 10, 2, 4);
        checkBoth("duplicate timestamps with window=1", new int[]{7, 7, 7, 10, 10}, 1, 7, 3);
        checkBoth("late busiest cluster", new int[]{0, 20, 21, 22, 23}, 5, 20, 4);
        checkBoth("negative timestamps", new int[]{-15, -14, -10, 0, 1}, 3, -15, 2);

        // Unsorted input in BruteForce matches sorted Efficient (including tie-breaking)
        int[] unsorted = {25, 14, 12, 4, 13, 3, 1};
        int[] sortedCopy = unsorted.clone();
        Arrays.sort(sortedCopy);
        BruteForce.Result slowUnsorted = BruteForce.busiestWindow(unsorted, 5);
        Efficient.Result fastSorted = Efficient.busiestWindow(sortedCopy, 5);
        checkTrue("brute force handles unsorted input with tie-breaking",
                slowUnsorted.startMinute == fastSorted.startMinute
                        && slowUnsorted.endMinute == fastSorted.endMinute
                        && slowUnsorted.orderCount == fastSorted.orderCount);

        // Input validation checks
        checkThrows("null times in BruteForce", () -> BruteForce.busiestWindow(null, 5));
        checkThrows("null times in Efficient", () -> Efficient.busiestWindow(null, 5));
        checkThrows("zero window in BruteForce", () -> BruteForce.busiestWindow(times, 0));
        checkThrows("negative window in Efficient", () -> Efficient.busiestWindow(times, -3));
        checkThrows("unsorted times in Efficient", () -> Efficient.busiestWindow(new int[]{10, 5, 12}, 5));

        // Randomized differential tests (deterministic seed)
        Random rng = new Random(99);
        boolean randomAllOk = true;
        for (int trial = 0; trial < 200; trial++) {
            int n = rng.nextInt(100);
            int[] t = new int[n];
            for (int i = 0; i < n; i++) {
                t[i] = rng.nextInt(40) - 5; // includes duplicates and negative values
            }
            Arrays.sort(t);
            int window = 1 + rng.nextInt(30);
            BruteForce.Result slow = BruteForce.busiestWindow(t, window);
            Efficient.Result fast = Efficient.busiestWindow(t, window);
            if (slow.startMinute != fast.startMinute
                    || slow.endMinute != fast.endMinute
                    || slow.orderCount != fast.orderCount) {
                randomAllOk = false;
                System.out.println("Mismatch on trial " + trial + " (window=" + window + "): "
                        + "brute=" + slow + ", efficient=" + fast);
                break;
            }
        }
        checkTrue("randomized differential tests (200 trials)", randomAllOk);

        System.out.println("M4 summary: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            throw new AssertionError("M4 tests failed: " + failed);
        }
    }
}
