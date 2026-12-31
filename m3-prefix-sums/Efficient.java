/**
 * M3: Revenue Analysis using Prefix Sums — Efficient implementation.
 *
 * Precomputes prefix sums of transaction amounts and uses binary search on
 * sorted timestamps to answer inclusive [startMinute, endMinute] queries
 * in O(log n) time per query after O(n) preprocessing.
 *
 * Precondition: transaction times must be sorted in nondecreasing order.
 */
public class Efficient {

    private final int[] times;
    private final long[] prefix;

    /**
     * Builds the prefix-sum structure from sorted transaction data.
     *
     * @param times   nondecreasing transaction timestamps (minutes after 8:00 AM)
     * @param amounts transaction amounts in integer rupees
     */
    public Efficient(int[] times, int[] amounts) {
        if (times == null || amounts == null || times.length != amounts.length) {
            throw new IllegalArgumentException("Times and amounts must be non-null and equal in length.");
        }
        this.times = times.clone();
        this.prefix = new long[amounts.length + 1];
        for (int i = 0; i < this.times.length; i++) {
            if (i > 0 && this.times[i] < this.times[i - 1]) {
                throw new IllegalArgumentException("Transaction times must be sorted in nondecreasing order.");
            }
            this.prefix[i + 1] = this.prefix[i] + amounts[i];
        }
    }

    /**
     * Returns the number of stored transactions.
     */
    public int size() {
        return times.length;
    }

    /**
     * Computes total revenue for all orders with startMinute <= time <= endMinute.
     *
     * @param startMinute inclusive start of the query interval
     * @param endMinute   inclusive end of the query interval
     * @return total revenue in the requested interval as a long
     */
    public long revenueBetween(int startMinute, int endMinute) {
        if (startMinute > endMinute) {
            throw new IllegalArgumentException("Start time must not be after end time.");
        }
        int left = lowerBound(times, startMinute); // first index with times[i] >= startMinute
        int right = upperBound(times, endMinute);  // first index with times[i] > endMinute
        return prefix[right] - prefix[left];
    }

    /**
     * Answers multiple inclusive [startMinute, endMinute] queries using prefix sums.
     *
     * @param queries array of {startMinute, endMinute} pairs
     * @return array of total revenues corresponding to each query
     */
    public long[] revenueBetweenBatch(int[][] queries) {
        if (queries == null) {
            throw new IllegalArgumentException("Queries must not be null.");
        }
        long[] results = new long[queries.length];
        for (int q = 0; q < queries.length; q++) {
            if (queries[q] == null || queries[q].length != 2) {
                throw new IllegalArgumentException("Each query must have exactly two elements: {start, end}.");
            }
            results[q] = revenueBetween(queries[q][0], queries[q][1]);
        }
        return results;
    }

    // Returns the smallest index in [0, a.length] such that a[idx] >= target.
    private static int lowerBound(int[] a, int target) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    // Returns the smallest index in [0, a.length] such that a[idx] > target.
    private static int upperBound(int[] a, int target) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] <= target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }
}
