public class Main {
    public static void main(String[] args) {
        int[] prices = {60, 45, 30, 80, 25};
        String[] names = {"Meal A", "Meal B", "Meal C", "Meal D", "Meal E"};
        int budget = 150;

        System.out.println("M2 - Brute Force");
        System.out.println(BruteForce.findBest(prices, names, budget));

        System.out.println("\nM2 - Recursion with Memoisation");
        System.out.println(Efficient.findBest(prices, names, budget));
    }
}
