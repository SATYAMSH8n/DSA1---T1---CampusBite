/**
 * M4: Lunch Rush Analysis using Sliding Window — Brute-Force implementation.
 *
 * Finds the busiest fixed-length half-open interval [start, start + windowMinutes)
 * by treating every observed order timestamp as a candidate start time and
 * scanning all orders to count how many fall inside that interval.
 */
public class BruteForce {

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
     * Works on both sorted and unsorted order timestamps. Ties are broken by choosing
     * the earliest startMinute.
     *
     * @param times         order timestamps (minutes after 8:00 AM)
     * @param windowMinutes positive fixed window length in minutes
     * @return Result containing best start, exclusive end, and maximum order count
     */
    public static Result busiestWindow(int[] times, int windowMinutes) {
        validate(times, windowMinutes);
        if (times.length == 0) {
            return new Result(0, windowMinutes, 0);
        }

        int bestStart = times[0];
        int bestCount = -1;
        for (int i = 0; i < times.length; i++) {
            int start = times[i];
            int count = 0;
            for (int t : times) {
                if (t >= start && (long) t - start < windowMinutes) {
                    count++;
                }
            }
            if (count > bestCount || (count == bestCount && start < bestStart)) {
                bestCount = count;
                bestStart = start;
            }
        }
        return new Result(bestStart, bestStart + windowMinutes, bestCount);
    }

    private static void validate(int[] times, int windowMinutes) {
        if (times == null) {
            throw new IllegalArgumentException("Times must not be null.");
        }
        if (windowMinutes <= 0) {
            throw new IllegalArgumentException("Window length must be positive.");
        }
    }
}
