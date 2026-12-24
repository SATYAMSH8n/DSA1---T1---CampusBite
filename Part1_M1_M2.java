import java.util.Arrays;

public class Part1_M1_M2 {
    // Seeded Linear Congruential Generator
    private long state;
    public Part1_M1_M2(long seed) { this.state = seed; }
    public int nextInt(int mod) {
        this.state = (1103515245L * this.state + 12345L) & 0x7FFFFFFFL;
        return (int) (this.state % mod);
    }

    // M1 Brute Force: O(n^2)
    public static int[] m1BruteForce(int[] txnIds) {
        int n = txnIds.length, ops = 0, repeats = 0, firstRepeat = -1;
        for (int i = 0; i < n; i++) {
            boolean isDup = false;
            for (int j = 0; j < i; j++) {
                ops++;
                if (txnIds[i] == txnIds[j]) { isDup = true; break; }
            }
            if (isDup) {
                repeats++;
                if (firstRepeat == -1) firstRepeat = txnIds[i];
            }
        }
        return new int[]{repeats, n - repeats, firstRepeat, ops};
    }

    // M1 Efficient (Count Array): O(n)
    public static int[] m1Efficient(int[] txnIds) {
        if (txnIds.length == 0) return new int[]{0, 0, -1, 0};
        int minId = txnIds[0], maxId = txnIds[0];
        for (int id : txnIds) {
            if (id < minId) minId = id;
            if (id > maxId) maxId = id;
        }
        int[] counts = new int[maxId - minId + 1];
        int ops = 0, repeats = 0, distinct = 0, firstRepeat = -1;
        for (int id : txnIds) {
            ops++;
            int idx = id - minId;
            if (counts[idx] == 0) distinct++;
            else {
                repeats++;
                if (firstRepeat == -1) firstRepeat = id;
            }
            counts[idx]++;
        }
        return new int[]{repeats, distinct, firstRepeat, ops};
    }

    // M2 Brute Force (Plain Recursion): O(2^n)
    static int m2BfOps, m2MemoOps;
    public static int m2BruteForce(int[] prices, int i, int rem) {
        m2BfOps++;
        if (i == prices.length || rem == 0) return 0;
        int best = m2BruteForce(prices, i + 1, rem);
        if (prices[i] <= rem) {
            best = Math.max(best, prices[i] + m2BruteForce(prices, i + 1, rem - prices[i]));
        }
        return best;
    }

    // M2 Efficient (Memoisation / DP): O(n * B)
    public static int m2Memo(int[] prices, int i, int rem, int[][] memo) {
        m2MemoOps++;
        if (i == prices.length || rem == 0) return 0;
        if (memo[i][rem] != -1) return memo[i][rem];
        int best = m2Memo(prices, i + 1, rem, memo);
        if (prices[i] <= rem) {
            best = Math.max(best, prices[i] + m2Memo(prices, i + 1, rem - prices[i], memo));
        }
        return memo[i][rem] = best;
    }

    public static void main(String[] args) {
        // M1 Worked Example
        int[] txns = {501, 502, 503, 502, 504, 501, 505, 502};
        int[] m1Opt = m1Efficient(txns);
        System.out.println("M1 PASS: repeats=" + m1Opt[0] + ", distinct=" + m1Opt[1] + ", first repeat=" + m1Opt[2]);

        // M1 Doubling Experiment
        System.out.printf("%n%8s | %12s | %10s%n", "n", "O(n^2) ops", "O(n) ops");
        Part1_M1_M2 gen = new Part1_M1_M2(2026);
        for (int n : new int[]{100, 200, 400, 800, 1600}) {
            int[] sample = new int[n];
            for (int i = 0; i < n; i++) sample[i] = 500 + gen.nextInt(n / 2 + 1);
            System.out.printf("%8d | %12d | %10d%n", n, m1BruteForce(sample)[3], m1Efficient(sample)[3]);
        }

        // M2 Worked Example
        int[] prices = {60, 45, 30, 80, 25};
        int budget = 150;
        m2BfOps = 0; m2MemoOps = 0;
        int[][] memo = new int[prices.length + 1][budget + 1];
        for (int[] row : memo) Arrays.fill(row, -1);

        int bfAns = m2BruteForce(prices, 0, budget);
        int memoAns = m2Memo(prices, 0, budget, memo);
        System.out.println("\nM2 PASS: best combo=" + memoAns + " (BF=" + bfAns + ")");
        System.out.println("M2 Calls -> BruteForce: " + m2BfOps + " | Memoised: " + m2MemoOps);
    }
}
