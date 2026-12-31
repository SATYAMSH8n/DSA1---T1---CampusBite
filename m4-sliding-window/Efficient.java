/**
 * M4: Lunch Rush Analysis using Sliding Window — Efficient O(n) implementation.
 *
 * Uses two forward-moving pointers over sorted order timestamps to find the
 * busiest fixed-length half-open interval [start, start + windowMinutes).
 *
 * Precondition: transaction times must be sorted in nondecreasing order.
 */
public class Efficient {

    /**
     * Immutable summary of the busiest fixed-length interval.
     */
    public static final class Result {
        public final int startMinute;
        public final int endMinute;
        public final int orderCount;

        public Result(int startMinute, int endMinute, int orderCount) {
            this.startMinute = startMinute;
            this.endMinute = endMinute;
            this.orderCount = orderCount;
        }

        @Override
        public String toString() {
            return "Start=" + startMinute + ", End(exclusive)=" + endMinute + ", Orders=" + orderCount;
        }
    }

    /**
     * Finds the busiest half-open interval [startMinute, startMinute + windowMinutes).
     * Ties are broken by choosing the earliest startMinute.
     *
     * @param times         nondecreasing order timestamps (minutes after 8:00 AM)
     * @param windowMinutes positive fixed window length in minutes
     * @return Result containing best start, exclusive end, and maximum order count
     */
    public static Result busiestWindow(int[] times, int windowMinutes) {
        if (times == null) {
            throw new IllegalArgumentException("Times must not be null.");
        }
        if (windowMinutes <= 0) {
            throw new IllegalArgumentException("Window length must be positive.");
        }
        for (int i = 1; i < times.length; i++) {
            if (times[i] < times[i - 1]) {
                throw new IllegalArgumentException("Transaction times must be sorted in nondecreasing order.");
            }
        }
        if (times.length == 0) {
            return new Result(0, windowMinutes, 0);
        }

        int left = 0;
        int right = 0;
        int bestStart = times[0];
        int bestCount = 0;

        while (left < times.length) {
            int start = times[left];
            while (right < times.length && (long) times[right] - start < windowMinutes) {
                right++;
            }
            int count = right - left;
            if (count > bestCount) {
                bestCount = count;
                bestStart = start;
            }
            left++;
        }
        return new Result(bestStart, bestStart + windowMinutes, bestCount);
    }
}
