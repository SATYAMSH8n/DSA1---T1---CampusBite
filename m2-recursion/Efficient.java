public class Efficient {
    public static class Result {
        public int bestTotal;
        public String selectedItems;

        Result(int bestTotal, String selectedItems) {
            this.bestTotal = bestTotal;
            this.selectedItems = selectedItems;
        }

        @Override
        public String toString() {
            return "Selected items: " + selectedItems
                    + "\nTotal price: Rs " + bestTotal;
        }
    }

    private static int[][] memo;
    private static boolean[][] computed;

    public static Result findBest(int[] prices, String[] names, int budget) {
        if (prices == null || names == null || prices.length != names.length
                || budget < 0) {
            throw new IllegalArgumentException("Invalid input");
        }
        for (int price : prices) {
            if (price < 0) {
                throw new IllegalArgumentException("Prices cannot be negative");
            }
        }

        memo = new int[prices.length + 1][budget + 1];
        computed = new boolean[prices.length + 1][budget + 1];

        int best = solve(prices, 0, budget);
        StringBuilder selected = new StringBuilder();
        reconstruct(prices, names, 0, budget, selected);

        return new Result(best,
                selected.length() == 0 ? "None" : selected.toString());
    }

    // Returns the maximum amount achievable from index onward.
    private static int solve(int[] prices, int index, int remaining) {
        if (index == prices.length) {
            return 0;
        }
        if (computed[index][remaining]) {
            return memo[index][remaining];
        }

        int skip = solve(prices, index + 1, remaining);
        int take = 0;

        if (prices[index] <= remaining) {
            take = prices[index]
                    + solve(prices, index + 1, remaining - prices[index]);
        }

        memo[index][remaining] = Math.max(skip, take);
        computed[index][remaining] = true;
        return memo[index][remaining];
    }

    private static void reconstruct(int[] prices, String[] names,
                                    int index, int remaining,
                                    StringBuilder selected) {
        if (index == prices.length) {
            return;
        }

        int skip = solve(prices, index + 1, remaining);
        int take = -1;

        if (prices[index] <= remaining) {
            take = prices[index]
                    + solve(prices, index + 1, remaining - prices[index]);
        }

        // Prefer taking an item when it preserves an optimal total.
        if (take >= 0 && take >= skip
                && take == solve(prices, index, remaining)) {
            if (selected.length() > 0) {
                selected.append(", ");
            }
            selected.append(names[index]);
            reconstruct(prices, names, index + 1,
                    remaining - prices[index], selected);
        } else {
            reconstruct(prices, names, index + 1, remaining, selected);
        }
    }
}
