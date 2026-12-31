# M1: Hashing — Transaction ID Analysis

Person 1 implementation for CampusBite Milestone 1 (Hashing).

## Problem

Given an array of transaction IDs, compute:
- `repeats`: total number of duplicate occurrences.
- `distinct`: count of unique transaction IDs.
- `firstRepeat`: the first transaction ID encountered for a second time (`null` if none).

## Files

- `BruteForce.java` — nested-loop comparison to detect repeats and a `HashSet` to count distinct IDs.
- `Efficient.java` — single-pass `HashMap` frequency counting (also supports arbitrary/negative IDs without range-sized arrays).
- `Main.java` — runs both implementations on the sample transaction list `{501, 502, 503, 502, 504, 501, 505, 502}`.
- `Test.java` — test suite verifying both implementations across edge cases.

## Complexity

| Approach | Time Complexity | Space Complexity |
| --- | --- | --- |
| Brute Force (`BruteForce.java`) | O(n²) | O(k) for distinct IDs |
| Efficient Hashing (`Efficient.java`) | O(n) average | O(k) for distinct IDs |

## How to Compile and Run

```bash
cd m1-hashing
javac *.java
java Main
java Test
```
