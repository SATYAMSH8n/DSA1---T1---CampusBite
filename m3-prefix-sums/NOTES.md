# M3 – Revenue Analysis Using Prefix Sums

Person 2 implementation for CampusBite Milestone 3 (Prefix Sums).

## Problem
Given canteen transaction timestamps (`times`) and transaction amounts (`amounts`), calculate the total revenue for any inclusive time interval `[startMinute, endMinute]`.

- Time is measured in minutes after 8:00 AM (e.g., `240` = 12:00 PM).
- Amounts are represented in integer rupees (`int[]`), and totals are returned as `long` to prevent overflow.

## Files
- `BruteForce.java` — scans all transactions for each query (`revenueBetween`, `revenueBetweenBatch`).
- `Efficient.java` — precomputes a `long[]` prefix-sum array and uses binary search (`lowerBound`, `upperBound`) to answer inclusive time-range queries (`revenueBetween`, `revenueBetweenBatch`).
- `Test.java` — automated test suite (29 checks including edge cases, validation checks, worked example, and 200 randomized differential trials).
- `Main.java` — runs both implementations on sample queries and supports `--bench` for performance benchmarking.
- `NOTES.md` — approach, complexity, correctness proof, edge cases, and measurements.

## Approach
1. **Brute Force**: Loop through every index `i`; if `startMinute <= times[i] <= endMinute`, add `amounts[i]` to a `long` total. Works even when `times` is unsorted.
2. **Efficient (Prefix Sums + Binary Search)**:
   - Construct `prefix` of length `n + 1` with `prefix[0] = 0` and `prefix[i + 1] = prefix[i] + amounts[i]`.
   - Clone `times` defensively and verify it is sorted in nondecreasing order.
   - For an inclusive query `[startMinute, endMinute]`:
     - `left = lowerBound(times, startMinute)` (smallest index with `times[idx] >= startMinute`)
     - `right = upperBound(times, endMinute)` (smallest index with `times[idx] > endMinute`)
     - Return `prefix[right] - prefix[left]`.

## Complexity

| Approach | Preprocessing | Per Query | For `q` Queries | Extra Space |
| --- | --- | --- | --- | --- |
| Brute Force (`BruteForce.java`) | O(1) | O(n) | O(n · q) | O(1) |
| Prefix Sums + Binary Search (`Efficient.java`) | O(n) | O(log n) | O(n + q log n) | O(n) |

*(When queries are given directly by array index `[l, r]` rather than timestamp, prefix sums answer each query in O(1), yielding O(n + q) total time.)*

## Correctness
- **Prefix-sum invariant**: By induction, `prefix[k]` equals the exact sum of `amounts[0 .. k - 1]`. For any `0 <= left <= right <= n`, `prefix[right] - prefix[left]` equals the sum of `amounts[left .. right - 1]`.
- **Boundary proof**: Since `times` is sorted in nondecreasing order:
  - Every index `< left` satisfies `times[i] < startMinute` (excluded).
  - Every index in `[left, right)` satisfies `startMinute <= times[i] <= endMinute` (included, including all duplicate timestamps at either boundary).
  - Every index `>= right` satisfies `times[i] > endMinute` (excluded).
- Therefore `prefix[right] - prefix[left]` matches the exact inclusive sum. If no transactions fall in `[startMinute, endMinute]` (or input is empty), `left == right`, so the difference is `0`.
- Binary search computes `mid = lo + (hi - lo) / 2` and compares values directly, avoiding integer overflow even for extreme bounds (`Integer.MIN_VALUE`, `Integer.MAX_VALUE`).

## Assumptions & Edge Cases Covered
- `Efficient` requires `times` sorted in nondecreasing order (throws `IllegalArgumentException` otherwise).
- Equal timestamps (multiple orders in the same minute) are fully supported.
- Covered edge cases: empty input, single order (matched/missed), single-minute query with/without duplicates, gap with no matching orders, full range beyond bounds, queries before first / after last order, zero and negative amounts (refunds), negative timestamps, `long` overflow prevention (`Integer.MAX_VALUE + Integer.MAX_VALUE`), extreme query bounds, invalid arguments (`null`, length mismatch, `start > end`, malformed query), defensive copy immutability, and 200 × 10 randomized differential queries against `BruteForce`.

## How to Compile, Test, and Run
Requires Java 11 or newer.

```bash
cd m3-prefix-sums
javac *.java
java Test
java Main
```

To verify strict Java 11 compatibility from any newer JDK:

```bash
javac --release 11 *.java
```

Do not commit generated `.class` files.

## Performance Measurement Instructions
Run the built-in benchmark (includes JIT warm-up, `System.nanoTime()` timing, and checksum verification against `BruteForce`):

```bash
cd m3-prefix-sums
javac *.java
java Main --bench
```

For cleaner isolated measurements, close heavy background apps and run the command 3 times, recording the median.

### Measured Results (`java Main --bench`, `q = 5000` queries)

| `n` (orders) | BruteForce (ms) | Efficient Build (ms) | Efficient Queries (ms) | Efficient Total (ms) | Speedup |
| --- | --- | --- | --- | --- | --- |
| 10,000 | 14.32 | 0.15 | 0.84 | 0.99 | 14.5× |
| 50,000 | 62.28 | 0.18 | 0.58 | 0.77 | 81.4× |
| 100,000 | 124.40 | 0.56 | 0.70 | 1.26 | 98.8× |

*(Single run measured on local machine after warm-up; exact milliseconds vary by hardware and JVM version.)*
