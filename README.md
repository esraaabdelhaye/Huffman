# CSE321 Analysis and Design of Algorithms: Assignment 2


| Part | Problem | Approach | Details |
|---|---|---|---|
| 1 | Weighted activity selection | Dynamic programming with binary search, O(n log n) | [activity/README.md](activity/README.md) |
| 2 | File compression | Canonical Huffman coding over `n`-byte blocks | [huffman/README.md](huffman/README.md) |

## Repository Layout

```
├── activity/       # Part 1 source and test cases
├── huffman/        # Part 2 source and JUnit tests
└── submissions/    # the two runnable jars (sources included)
```

## Quick Start

Requires Java 21 or newer. Run from the repository root (PowerShell).

```powershell
# Part 1: writes <input name>_23010276.out next to the input
java -jar submissions\activity_23010276.jar "C:\full\path\test1.in"

# Part 2: compress with block size n, then decompress
java -jar submissions\huffman_23010276.jar c "C:\full\path\abc.exe" 2
java -jar submissions\huffman_23010276.jar d "C:\full\path\23010276.2.abc.exe.hc"
```

Decompression writes `extracted.23010276.2.abc.exe` next to the `.hc` file.

## Results Summary (Part 2)

| File | Best `n` | Our ratio | 7-Zip ratio |
|---|---|---|---|
| `gbbct10_old.seq` | 4 | 0.3525 | 0.2332 |
| Greedy algorithms lecture PDF | 1 | 0.9447 | 0.7017 |

Ratio = compressed size / original size (lower is better).