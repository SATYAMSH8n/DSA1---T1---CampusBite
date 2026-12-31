# CampusBite: Canteen Order Analytics
Team 1, Department of FED (Data Structures and Algorithms 1, 2026-27)

Faculty: Dr Nallabothu Shivakrishna (`shivakrishnan`)

| Member | Roll no | GitHub profile |
|--------|---------|----------------|
| N.Satyamsh (leader) | 2620030074 | https://github.com/SATYAMSH8n |
| Ram Ganesh | 2620030022 | [GitHub profile](https://github.com/kotturamganesh) |
| Bhuvan | 2620030121 | To be added |

## Abstract
CampusBite analyzes campus canteen order data (timestamps, item IDs, amounts, and UPI transaction IDs) so canteen managers can detect duplicate payments, choose meal combinations within a budget, compute revenue across time intervals, locate peak lunch-rush windows, and simulate customer queues. Every module compares brute-force and optimized Java implementations with tests and Big-O analysis.
Full abstract: `Project_Abstract_Format.docx(DSA-sem2).pdf`

## Folders
- `m1-hashing/` — Module 1 (CO1): Counting and hashing for duplicate transaction detection (Person 1)
- `m2-recursion/` — Module 2 (CO2): Recursion and memoisation for best meal combination within budget (Person 1)
- `m3-prefix-sums/` — Module 3: Prefix sums with binary search for inclusive time-range revenue queries (Person 2)
- `m4-sliding-window/` — Module 4: Sliding window for busiest fixed-length lunch-rush interval (Person 2)
- `m5-binary-search/` — Module 5: Pending (Person 3)
- `m6-*/` — Module 6: Pending (Person 3)
- `Person1_Complete_Code.txt` — Combined reference copy added by Person 1

## How to run
Requirements: Java 11 or newer

- Module 1:
  ```bash
  cd m1-hashing && javac *.java && java Main && java Test
  ```
- Module 2:
  ```bash
  cd m2-recursion && javac *.java && java Main && java Test
  ```
- Module 3:
  ```bash
  cd m3-prefix-sums && javac *.java && java Test && java Main
  # Optional benchmark:
  java Main --bench
  ```
- Module 4:
  ```bash
  cd m4-sliding-window && javac *.java && java Test && java Main
  # Optional benchmark:
  java Main --bench
  ```

## Module status
| Module | Technique | Brute force | Efficient | Tests | Matches worked example |
|--------|-----------|-------------|-----------|-------|------------------------|
| M1 | Counting and hashing | Done | Done | Done | Yes |
| M2 | Recursion / backtracking / memoisation | Done | Done | Done | Yes |
| M3 | Prefix sums | Done | Done | Done (29/29) | Yes |
| M4 | Sliding window | Done | Done | Done (20/20) | Verified (brute-force match) |
| M5 | Binary search | Not started | Not started | Not started | Pending |
| M6 | Queue simulation | Not started | Not started | Not started | Pending |

## Progress
| Week | Target | Status | Done by |
|------|--------|--------|---------|
| 1 | Data generator, M1 | M1 done | Person 1 |
| 2 | M1 and M2 (Review 1) | Done | Person 1 |
| 3 | M3 | Done | Person 2 |
| 4 | M3 complete | Done | Person 2 |
| 5 | M4 | Done | Person 2 |
| 6 | M5 | Not started | Person 3 |
| 7 | M6 | Not started | Person 3 |
| 8 | Integration, report, demo | Not started | Team |
