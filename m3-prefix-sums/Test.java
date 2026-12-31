import java.util.Arrays;
import java.util.Random;

/**
 * M3 Test Suite: verifies BruteForce and Efficient prefix-sum implementations
 * across standard queries, boundary/edge cases, validation errors, and
 * randomized differential tests.
 */
public class Test {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, long expected, long actual) {
        if (expected == actual) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void checkBoth(String name, int[] times, int[] amounts,
                                  int start, int end, long expected) {
        long brute = BruteForce.revenueBetween(times, amounts, start, end);
        long fast = new Efficient(times, amounts).revenueBetween(start, end);
        if (brute == expected && fast == expected) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name
                    + " (expected " + expected + ", brute=" + brute + ", efficient=" + fast + ")");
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
        int[] times = {5, 10, 10, 20, 25, 30};
        int[] amounts = {20, 40, 15, 60, 25, 50};

        // Core inclusive range cases
        checkBoth("inclusive range [10, 25]", times, amounts, 10, 25, 140);
        checkBoth("single minute with duplicates [10, 10]", times, amounts, 10, 10, 55);
        checkBoth("single minute single order [20, 20]", times, amounts, 20, 20, 60);
        checkBoth("single minute no order [15, 15]", times, amounts, 15, 15, 0);
        checkBoth("no matching orders in gap [11, 19]", times, amounts, 11, 19, 0);
        checkBoth("full range beyond bounds [0, 100]", times, amounts, 0, 100, 210);
        checkBoth("exact first-to-last bounds [5, 30]", times, amounts, 5, 30, 210);
        checkBoth("before first order [0, 4]", times, amounts, 0, 4, 0);
        checkBoth("after last order [31, 60]", times, amounts, 31, 60, 0);

        // Edge cases
        checkBoth("empty input", new int[0], new int[0], 0, 50, 0);
        checkBoth("single order matched", new int[]{12}, new int[]{75}, 12, 12, 75);
        checkBoth("single order missed", new int[]{12}, new int[]{75}, 13, 20, 0);
        checkBoth("all identical timestamps", new int[]{8, 8, 8, 8}, new int[]{10, 20, 30, 40}, 8, 8, 100);
        checkBoth("zero and negative amounts (refunds)", new int[]{1, 2, 3, 4}, new int[]{100, 0, -30, 50}, 1, 4, 120);
        checkBoth("negative timestamps", new int[]{-10, -5, 0, 5}, new int[]{10, 20, 30, 40}, -6, 0, 50);
        checkBoth("long overflow prevention",
                new int[]{1, 2},
                new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE},
                1, 2,
                2L * Integer.MAX_VALUE);
        checkBoth("extreme query bounds", times, amounts, Integer.MIN_VALUE, Integer.MAX_VALUE, 210);

        // Worked example indexed slots (compatible with earlier team example)
        int[] slotTimes = {0, 1, 2, 3, 4, 5, 6};
        int[] slotAmounts = {450, 1200, 2300, 3100, 2800, 900, 600};
        int[][] workedQueries = {{2, 4}, {0, 6}};
        long[] workedBrute = BruteForce.revenueBetweenBatch(slotTimes, slotAmounts, workedQueries);
        long[] workedFast = new Efficient(slotTimes, slotAmounts).revenueBetweenBatch(workedQueries);
        long[] workedExpected = {8200, 11350};
        boolean batchOk = Arrays.equals(workedExpected, workedBrute) && Arrays.equals(workedExpected, workedFast);
        check("worked example batch queries", 1, batchOk ? 1 : 0);

        // Unsorted input still works in BruteForce
        check("brute force handles unsorted input", 115,
                BruteForce.revenueBetween(new int[]{30, 10, 20, 10}, new int[]{50, 40, 60, 15}, 10, 20));

        // Defensive copy check
        int[] mutableTimes = {1, 5, 10};
        int[] mutableAmounts = {10, 20, 30};
        Efficient snapshot = new Efficient(mutableTimes, mutableAmounts);
        mutableTimes[1] = 999;
        mutableAmounts[1] = 9999;
        check("defensive copy preserves snapshot", 60, snapshot.revenueBetween(1, 10));

        // Input validation checks
        checkThrows("null times in Efficient", () -> new Efficient(null, new int[]{1}));
        checkThrows("null amounts in Efficient", () -> new Efficient(new int[]{1}, null));
        checkThrows("length mismatch in Efficient", () -> new Efficient(new int[]{1, 2}, new int[]{10}));
        checkThrows("unsorted times in Efficient", () -> new Efficient(new int[]{5, 3, 8}, new int[]{1, 2, 3}));
        checkThrows("start > end in Efficient", () -> snapshot.revenueBetween(20, 10));
        checkThrows("start > end in BruteForce", () -> BruteForce.revenueBetween(times, amounts, 20, 10));
        checkThrows("null queries in Efficient", () -> snapshot.revenueBetweenBatch(null));
        checkThrows("malformed query in BruteForce",
                () -> BruteForce.revenueBetweenBatch(times, amounts, new int[][]{{10}}));

        // Randomized differential tests (deterministic seed)
        Random rng = new Random(42);
        boolean randomAllOk = true;
        for (int trial = 0; trial < 200; trial++) {
            int n = rng.nextInt(80);
            int[] t = new int[n];
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                t[i] = rng.nextInt(30); // encourages duplicates
                a[i] = rng.nextInt(200) - 20; // includes zero/refunds
            }
            Arrays.sort(t);
            Efficient fast = new Efficient(t, a);
            for (int q = 0; q < 10; q++) {
                int x = rng.nextInt(40) - 5;
                int y = rng.nextInt(40) - 5;
                int start = Math.min(x, y);
                int end = Math.max(x, y);
                long expected = BruteForce.revenueBetween(t, a, start, end);
                long actual = fast.revenueBetween(start, end);
                if (expected != actual) {
                    randomAllOk = false;
                    System.out.println("Mismatch on trial " + trial + " query [" + start + ", " + end + "]"
                            + ": brute=" + expected + ", efficient=" + actual);
                    break;
                }
            }
            if (!randomAllOk) {
                break;
            }
        }
        check("randomized differential tests (200 trials x 10 queries)", 1, randomAllOk ? 1 : 0);

        System.out.println("M3 summary: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            throw new AssertionError("M3 tests failed: " + failed);
        }
    }
}
