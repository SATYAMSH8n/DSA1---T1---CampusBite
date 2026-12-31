public class Main {
    public static void main(String[] args) {
        int[] transactionIds = {501, 502, 503, 502, 504, 501, 505, 502};

        System.out.println("M1 - Brute Force");
        System.out.println(BruteForce.analyze(transactionIds));

        System.out.println("\nM1 - Efficient Hashing");
        System.out.println(Efficient.analyze(transactionIds));
    }
}
