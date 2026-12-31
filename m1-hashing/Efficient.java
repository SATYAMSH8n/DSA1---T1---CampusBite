import java.util.HashMap;
import java.util.Map;

public class Efficient {
    public static class Result {
        public int repeats;
        public int distinct;
        public Integer firstRepeat;

        Result(int repeats, int distinct, Integer firstRepeat) {
            this.repeats = repeats;
            this.distinct = distinct;
            this.firstRepeat = firstRepeat;
        }

        @Override
        public String toString() {
            return "repeats = " + repeats
                    + "\ndistinct = " + distinct
                    + "\nfirst repeat = " + firstRepeat;
        }
    }

    // HashMap avoids allocating a counting array based on transaction IDs.
    public static Result analyze(int[] ids) {
        Map<Integer, Integer> counts = new HashMap<>();
        int repeats = 0;
        Integer firstRepeat = null;

        for (int id : ids) {
            int oldCount = counts.containsKey(id) ? counts.get(id) : 0;

            if (oldCount == 1 && firstRepeat == null) {
                firstRepeat = id;
            }
            if (oldCount >= 1) {
                repeats++;
            }

            counts.put(id, oldCount + 1);
        }

        return new Result(repeats, counts.size(), firstRepeat);
    }
}
