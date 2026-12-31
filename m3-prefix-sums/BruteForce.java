/**
 * M3: Revenue Analysis using Prefix Sums — Brute-Force implementation.
 *
 * Calculates total canteen revenue for an inclusive time range
 * [startMinute, endMinute] by scanning every transaction.
 */
public class BruteForce {

    /**
     * Computes total revenue for all orders with startMinute <= time <= endMinute.
     * Works on both sorted and unsorted transaction arrays.
     *
     * @param times       transaction timestamps (minutes after 8:00 AM)
     * @param amounts     transaction amounts in integer rupees
     * @param startMinute inclusive start of the query interval
     * @param endMinute   inclusive end of the query interval
     * @return total revenue in the requested interval as a long
     */
    public static long revenueBetween(int[] times, int[] amounts, int startMinute, int endMinute) {
        validate(times, amounts, startMinute, endMinute);
        long total = 0L;
        for (int i = 0; i < times.length; i++) {
            if (times[i] >= startMinute && times[i] <= endMinute) {
                total += amounts[i];
            }
        }
        return total;
    }

    /**
     * Answers multiple inclusive [startMinute, endMinute] queries using brute force.
     *
     * @param times   transaction timestamps (minutes after 8:00 AM)
     * @param amounts transaction amounts in integer rupees
     * @param queries array of {startMinute, endMinute} pairs
     * @return array of total revenues corresponding to each query
     */
    public static long[] revenueBetweenBatch(int[] times, int[] amounts, int[][] queries) {
        if (times == null || amounts == null || times.length != amounts.length) {
            throw new IllegalArgumentException("Times and amounts must be non-null and equal in length.");
        }
        if (queries == null) {
            throw new IllegalArgumentException("Queries must not be null.");
        }
        long[] results = new long[queries.length];
        for (int q = 0; q < queries.length; q++) {
            if (queries[q] == null || queries[q].length != 2) {
                throw new IllegalArgumentException("Each query must have exactly two elements: {start, end}.");
            }
            results[q] = revenueBetween(times, amounts, queries[q][0], queries[q][1]);
        }
        return results;
    }

    private static void validate(int[] times, int[] amounts, int startMinute, int endMinute) {
        if (times == null || amounts == null || times.length != amounts.length) {
            throw new IllegalArgumentException("Times and amounts must be non-null and equal in length.");
        }
        if (startMinute > endMinute) {
            throw new IllegalArgumentException("Start time must not be after end time.");
        }
    }
}
