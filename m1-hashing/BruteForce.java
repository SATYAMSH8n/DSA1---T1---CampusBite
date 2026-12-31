import java.util.HashSet;
import java.util.Set;

public class BruteForce {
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

    public static Result analyze(int[] ids) {
        int repeats = 0;
        Integer firstRepeat = null;

        for (int i = 0; i < ids.length; i++) {
            boolean seenBefore = false;

            for (int j = 0; j < i; j++) {
                if (ids[i] == ids[j]) {
                    seenBefore = true;
                    break;
                }
            }

            if (seenBefore) {
                repeats++;
                if (firstRepeat == null) {
                    firstRepeat = ids[i];
                }
            }
        }

        Set<Integer> unique = new HashSet<>();
        for (int id : ids) {
            unique.add(id);
        }

        return new Result(repeats, unique.size(), firstRepeat);
    }
}
