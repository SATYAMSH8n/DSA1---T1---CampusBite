public class BruteForce {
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

    private static int best;
    private static String bestSelection;

    public static Result findBest(int[] prices, String[] names, int budget) {
        if (prices == null || names == null || prices.length != names.length
                || budget < 0) {
            throw new IllegalArgumentException("Invalid input");
        }

        best = 0;
        bestSelection = "None";
        search(prices, names, budget, 0, 0, new StringBuilder());
        return new Result(best, bestSelection);
    }

    private static void search(int[] prices, String[] names, int budget,
                               int index, int total, StringBuilder chosen) {
        if (total > budget) {
            return;
        }

        if (total > best) {
            best = total;
            bestSelection = chosen.length() == 0
                    ? "None" : chosen.toString();
        }

        if (index == prices.length) {
            return;
        }

        // Choice 1: include this item.
        int oldLength = chosen.length();
        if (chosen.length() > 0) {
            chosen.append(", ");
        }
        chosen.append(names[index]);
        search(prices, names, budget, index + 1,
                total + prices[index], chosen);
        chosen.setLength(oldLength);

        // Choice 2: skip this item.
        search(prices, names, budget, index + 1, total, chosen);
    }
}
