public class Test {
    private static void check(String name, int[] prices, String[] names,
                              int budget, int expected) {
        BruteForce.Result brute = BruteForce.findBest(prices, names, budget);
        Efficient.Result fast = Efficient.findBest(prices, names, budget);

        boolean passed = brute.bestTotal == expected
                && fast.bestTotal == expected;

        System.out.println((passed ? "PASS: " : "FAIL: ") + name
                + " | expected Rs " + expected
                + " | brute Rs " + brute.bestTotal
                + " | efficient Rs " + fast.bestTotal);

        if (!passed) {
            System.out.println("Brute: " + brute);
            System.out.println("Efficient: " + fast);
        }
    }

    public static void main(String[] args) {
        check("Provided example",
                new int[]{60, 45, 30, 80, 25},
                new String[]{"Meal A", "Meal B", "Meal C", "Meal D", "Meal E"},
                150, 150);

        check("Empty prices", new int[]{}, new String[]{}, 150, 0);
        check("Zero budget", new int[]{10, 20}, new String[]{"A", "B"}, 0, 0);
        check("No item fits", new int[]{50, 60}, new String[]{"A", "B"}, 20, 0);
        check("Exact budget", new int[]{40, 60}, new String[]{"A", "B"}, 100, 100);
        check("Best below budget", new int[]{40, 50, 70},
                new String[]{"A", "B", "C"}, 100, 90);
        check("Single item", new int[]{35}, new String[]{"Snack"}, 40, 35);
        check("Multiple combinations", new int[]{20, 30, 40, 50},
                new String[]{"A", "B", "C", "D"}, 70, 70);
    }
}
