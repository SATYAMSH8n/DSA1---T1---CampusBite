import java.util.Arrays;

public class Part2_M3_M4 {

    // M3 Brute Force: O(n * q)
    public static int[] m3BruteForce(int[] rev, int[][] queries) {
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int l = queries[q][0];
            int r = queries[q][1];
            int sum = 0;
            for (int i = l; i <= r; i++) {
                sum += rev[i];
            }
            ans[q] = sum;
        }
        return ans;
    }

    // M3 Efficient (Prefix Sums): O(n + q)
    public static int[] m3Efficient(int[] rev, int[][] queries) {
        int[] prefix = new int[rev.length + 1];
        for (int i = 0; i < rev.length; i++) {
            prefix[i + 1] = prefix[i] + rev[i];
        }
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int l = queries[q][0];
            int r = queries[q][1];
            ans[q] = prefix[r + 1] - prefix[l];
        }
        return ans;
    }

    // M4 Brute Force: O(n * k)
    public static int[] m4BruteForce(int[] totals, int window) {
        int maxSum = Integer.MIN_VALUE;
        int bestStart = -1;
        int ops = 0;
        for (int i = 0; i <= totals.length - window; i++) {
            int sum = 0;
            for (int j = i; j < i + window; j++) {
                sum += totals[j];
                ops++;
            }
            if (sum > maxSum) {
                maxSum = sum;
                bestStart = i;
            }
        }
        return new int[]{maxSum, bestStart, ops};
    }

    // M4 Efficient (Sliding Window): O(n)
    public static int[] m4Efficient(int[] totals, int window) {
        int currSum = 0;
        int ops = 0;
        for (int i = 0; i < window; i++) {
            currSum += totals[i];
            ops++;
        }
        int maxSum = currSum;
        int bestStart = 0;
        for (int i = window; i < totals.length; i++) {
            currSum += totals[i] - totals[i - window];
            ops++;
            if (currSum > maxSum) {
                maxSum = currSum;
                bestStart = i - window + 1;
            }
        }
        return new int[]{maxSum, bestStart, ops};
    }

    public static void main(String[] args) {
        int[] rev = {450, 1200, 2300, 3100, 2800, 900, 600};

        // M3 Worked Example
        int[][] queries = {{2, 4}, {0, 6}};
        int[] m3Bf = m3BruteForce(rev, queries);
        int[] m3Opt = m3Efficient(rev, queries);
        if (!Arrays.equals(m3Opt, new int[]{8200, 11350}) || !Arrays.equals(m3Bf, m3Opt)) {
            throw new AssertionError("M3 failed");
        }
        System.out.println("M3 PASS: " + Arrays.toString(m3Opt) + " (BF=" + Arrays.toString(m3Bf) + ")");

        // M4 Worked Example
        int[] m4Bf = m4BruteForce(rev, 3);
        int[] m4Opt = m4Efficient(rev, 3);
        if (m4Bf[0] != 8200 || m4Bf[1] != 2 || m4Opt[0] != 8200 || m4Opt[1] != 2) {
            throw new AssertionError("M4 failed");
        }
        System.out.println("M4 PASS: sum=" + m4Opt[0] + " starting at index " + m4Opt[1]
                + " (ops: BF=" + m4Bf[2] + ", Window=" + m4Opt[2] + ")");
    }
}