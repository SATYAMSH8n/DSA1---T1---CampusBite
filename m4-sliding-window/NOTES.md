# M4 – Lunch Rush Analysis Using Sliding Window

Person 2 implementation for CampusBite Milestone 4 (Sliding Window).

## Problem
Given canteen order timestamps (`times`) and a fixed positive window length (`windowMinutes`), find the busiest time interval based on the number of orders placed during that interval.

- Time is measured in minutes after 8:00 AM (e.g., `270` = 12:30 PM).
- Window convention is **half-open**: `[startMinute, startMinute + windowMinutes)`. An order arriving exactly at `startMinute + windowMinutes` belongs to the next interval, not the current one.
- Tie-breaking: if multiple intervals achieve the same maximum count, the earliest `startMinute` is returned.

## Files
- `BruteForce.java` — treats each observed order timestamp as a candidate window start and scans all orders (`busiestWindow`).
- `Efficient.java` — two-pointer sliding window over sorted order timestamps (`busiestWindow`).
- `Test.java` — automated test suite (20 checks across multiple window sizes, edge cases, validation checks, and 200 randomized differential trials).
- `Main.java` — runs both implementations across window sizes `5, 10, 15, 30, 60` minutes and supports `--bench` for performance benchmarking.
- `NOTES.md` — approach, complexity, correctness proof, edge cases, and measurements.

## Approach
1. **Brute Force**: For each order timestamp `start = times[i]`, scan every order `t` and count those satisfying `start <= t < start + windowMinutes`. Track the maximum count and earliest tied start time. Works on both sorted and unsorted arrays.
2. **Efficient (Sliding Window / Two Pointers)**:
   - Verify `times` is non-null, `windowMinutes > 0`, and `times` is sorted in nondecreasing order.
   - Maintain two indices `left = 0` and `right = 0`.
   - For each `left` from `0` to `n - 1`:
     - Advance `right` while `right < n` and `(long) times[right] - times[left] < windowMinutes`.
     - The number of orders inside `[times[left], times[left] + windowMinutes)` is `right - left`.
     - Update `bestCount` and `bestStart` strictly when `count > bestCount` (preserving earliest start on ties).
   - Subtraction in `long` avoids overflow from `times[left] + windowMinutes`.

## Complexity

| Approach | Time Complexity | Extra Space |
| --- | --- | --- |
| Brute Force (`BruteForce.java`) | O(n²) | O(1) |
| Sliding Window (`Efficient.java`) | O(n) | O(1) |

*(If input timestamps are unsorted before calling `Efficient`, sorting first takes O(n log n) time.)*

## Correctness
1. **Why candidate starts can be restricted to observed order times**: Consider any busiest half-open interval `[s, s + W)`. If `s` is not equal to an order timestamp, sliding `s` forward to the first order inside `[s, s + W)` cannot lose any orders currently inside the window and can only include additional orders on the right. Thus an optimal interval starting at an observed order timestamp always exists.
2. **Why `right` never moves backward**: Because `times` is sorted in nondecreasing order, advancing `left` implies `times[left + 1] >= times[left]`, so `times[left + 1] + W >= times[left] + W`. Every order that fell strictly before `times[left] + W` also falls strictly before `times[left + 1] + W`.
3. **Exact count and linear work**: When the inner `while` loop stops, `times[left .. right - 1]` are exactly the orders in `[times[left], times[left] + W)`, so `right - left` is the exact count. Because `left` and `right` only increment and each visits at most `n` positions, the total number of loop iterations is at most `2n` → **O(n)** time.
4. **Tie-breaking with duplicates**: On duplicate timestamps `t`, the first occurrence achieves the largest `right - left`; later occurrences yield strictly smaller counts, so strict `count > bestCount` guarantees the earliest timestamp is retained.

## Different Window Sizes & Edge Cases Covered
- Window sizes tested on `{1, 3, 4, 12, 13, 14, 25}`: `1`, `3`, `5` (tie), `12`, `15`, and `30` (all orders fit).
- Demo (`Main.java`) evaluates window sizes `5`, `10`, `15`, `30`, and `60` minutes on a 20-order canteen schedule.
- Edge cases: empty input (returns `Start=0, End=window, Orders=0`), single order, exact half-open boundary exclusion (`{0, 5}` with window `5` → `1`), duplicate timestamps with window `1`, late busiest cluster, negative timestamps, unsorted input in `BruteForce` with tie-breaking, invalid arguments (`null`, `window <= 0`, unsorted input in `Efficient`), and 200 randomized differential trials against `BruteForce`.

## How to Compile, Test, and Run
Requires Java 11 or newer.

```bash
cd m4-sliding-window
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
Run the built-in benchmark (includes JIT warm-up, `System.nanoTime()` timing, and result verification against `BruteForce`):

```bash
cd m4-sliding-window
javac *.java
java Main --bench
```

For cleaner isolated measurements, close heavy background apps and run the command 3 times, recording the median.

### Measured Results (`java Main --bench`, `window = 15` minutes)

| `n` (orders) | BruteForce (ms) | Efficient (ms) | Max Orders | Speedup |
| --- | --- | --- | --- | --- |
| 5,000 | 16.23 | 0.13 | 130 | 121.4× |
| 15,000 | 54.64 | 0.16 | 362 | 337.7× |
| 30,000 | 218.34 | 0.19 | 701 | 1125.5× |

*(Single run measured on local machine after warm-up; exact milliseconds vary by hardware and JVM version.)*
