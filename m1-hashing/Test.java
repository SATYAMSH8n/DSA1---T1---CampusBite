public class Test {
    private static void check(String name, int[] input,
                              int expectedRepeats, int expectedDistinct,
                              Integer expectedFirstRepeat) {
        BruteForce.Result brute = BruteForce.analyze(input);
        Efficient.Result fast = Efficient.analyze(input);

        boolean passed =
                brute.repeats == expectedRepeats
                && brute.distinct == expectedDistinct
                && equal(brute.firstRepeat, expectedFirstRepeat)
                && fast.repeats == expectedRepeats
                && fast.distinct == expectedDistinct
                && equal(fast.firstRepeat, expectedFirstRepeat);

        System.out.println((passed ? "PASS: " : "FAIL: ") + name);
        if (!passed) {
            System.out.println("Brute force:\n" + brute);
            System.out.println("Efficient:\n" + fast);
        }
    }

    private static boolean equal(Integer a, Integer b) {
        return a == null ? b == null : a.equals(b);
    }

    public static void main(String[] args) {
        check("Provided example",
                new int[]{501, 502, 503, 502, 504, 501, 505, 502},
                3, 5, 502);
        check("Empty input", new int[]{}, 0, 0, null);
        check("Single transaction", new int[]{501}, 0, 1, null);
        check("No duplicates", new int[]{1, 2, 3}, 0, 3, null);
        check("All identical", new int[]{7, 7, 7}, 2, 1, 7);
        check("Multiple repeated IDs", new int[]{4, 5, 4, 6, 5}, 2, 3, 4);
        check("Negative IDs supported", new int[]{-1, 2, -1}, 1, 2, -1);
    }
}
