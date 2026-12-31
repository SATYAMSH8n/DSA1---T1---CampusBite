# M2: Recursion and Memoisation — Best Meal Combination Within Budget

Person 1 implementation for CampusBite Milestone 2 (Recursion and Memoisation).

## Problem

Given meal prices, meal names, and a budget, find the subset of meals with the maximum total price that does not exceed the budget, and return both the total price and the selected meal names.

## Files

- `BruteForce.java` — recursive include/skip search over all subsets with budget pruning.
- `Efficient.java` — top-down recursion with 2D memoisation (`index`, `remaining`) plus optimal subset reconstruction.
- `Main.java` — runs both implementations on the sample menu `{60, 45, 30, 80, 25}` with budget `150`.
- `Test.java` — test suite verifying both implementations across edge cases.

## Complexity

| Approach | Time Complexity | Space Complexity |
| --- | --- | --- |
| Brute Force (`BruteForce.java`) | O(2ⁿ) | O(n) |
| Recursion + Memoisation (`Efficient.java`) | O(n × budget) | O(n × budget) |

## How to Compile and Run

```bash
cd m2-recursion
javac *.java
java Main
java Test
```
