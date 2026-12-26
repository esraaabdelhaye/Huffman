# Huffman File Compressor

CSE321 Analysis and Design of Algorithms, Assignment 2, Part 2
Esraa Abdelhay Mohamed (ID: 23010276)

Compresses and decompresses any file using canonical Huffman coding, treating each block of `n` bytes as one symbol.

## How to Run

Requires Java 21 or newer. `n` must be at least 1. Run from the folder that contains the jar (PowerShell).

```powershell
# compress
java -jar huffman_23010276.jar c "C:\full\path\abc.exe" 2

# decompress
java -jar huffman_23010276.jar d "C:\full\path\23010276.2.abc.exe.hc"
```

| Mode | Output (same folder as the input) | Prints |
|---|---|---|
| Compress | `23010276.<n>.abc.exe.hc` | sizes, ratio, time |
| Decompress | `extracted.23010276.<n>.abc.exe` | time |

For large files or large `n`, give Java more memory: `java -Xmx4g -jar ...`

### Run Commands for the Test Files

Run from the `huffman` folder (PowerShell):

**Using the JAR:**

```powershell
# gbbct10_old.seq (e.g., n = 4)
java -Xmx4g -jar huffman_23010276.jar c "test_files\gbbct10_old.seq" 4
java -Xmx4g -jar huffman_23010276.jar d "test_files\23010276.4.gbbct10_old.seq.hc"

# Greedy Algorithms Lecture PDF (e.g., n = 1)
java -jar huffman_23010276.jar c "test_files\Algorithms - Lectures 7 (Greedy algorithms).pdf" 1
java -jar huffman_23010276.jar d "test_files\23010276.1.Algorithms - Lectures 7 (Greedy algorithms).pdf.hc"
```

**Running `HuffmanMain` directly from the console (using `build`):**

```powershell
# gbbct10_old.seq (e.g., n = 4)
java -Xmx4g -cp build HuffmanMain c "test_files\gbbct10_old.seq" 4
java -Xmx4g -cp build HuffmanMain d "test_files\23010276.4.gbbct10_old.seq.hc"

# Greedy Algorithms Lecture PDF (e.g., n = 1)
java -cp build HuffmanMain c "test_files\Algorithms - Lectures 7 (Greedy algorithms).pdf" 1
java -cp build HuffmanMain d "test_files\23010276.1.Algorithms - Lectures 7 (Greedy algorithms).pdf.hc"
```

## Build the Jar

From `huffman/src`:

```powershell
Remove-Item ..\build -Recurse -Force -ErrorAction SilentlyContinue
javac --release 21 -d ..\build HuffmanMain.java
Copy-Item HuffmanMain.java, Compressor.java, Decompressor.java -Destination ..\build
Copy-Item data_structures, in_out, utils -Destination ..\build -Recurse -Force
jar --create --file ..\huffman_23010276.jar --main-class HuffmanMain -C ..\build .
```

## Tests

`test/HuffmanTest.java` uses JUnit 5 and checks that decompressed files match the originals byte for byte. Run it from IntelliJ with the project root as the working directory. The tests on the report files need them in `huffman/test_files/` and are skipped otherwise.

## Implementation

Compression reads the input twice, in chunks of about 64 KB:

1. Count the frequency of every distinct block, using an array for `n = 1` and a hash map otherwise.
2. Build the Huffman tree with a priority queue to get each code length.
3. Assign canonical codes by sorting on (code length, block bytes).
4. Write the header, then replace every block by its code.

The last block is zero-padded if the file size is not divisible by `n`. The original length is stored, so the padding is removed on decompression.

### Compressed File Format

| Field | Size (bytes) |
|---|---|
| Block size `n` | 4 |
| Original length | 8 |
| Number of distinct blocks `k` | 4 |
| For each block: its bytes and code length | `k(n+1)` |
| Encoded data (padded to a whole byte) | variable |

Only code lengths are stored; the decompressor rebuilds the canonical codes.

### Possible Header Optimization (Not Implemented)

Currently, the header stores 1 byte of `codeLength` for every distinct block (`k(n + 1)` bytes total). Because blocks are already in canonical order (grouped by code length), we could instead store `maxLen` (1 byte), the count of blocks at each length `count[1..maxLen]` (`4 * maxLen` bytes), and then only the raw block bytes (`kn` bytes):

**Current header (`16 + k(n + 1)` bytes):**

| Field | Size (bytes) |
|---|---|
| Block size `n` | 4 |
| Original length | 8 |
| Number of distinct blocks `k` | 4 |
| For each block: `symbol_i` + `len_i` | `k(n + 1)` |

**Optimized header (`17 + 4 * maxLen + kn` bytes):**

| Field | Size (bytes) |
|---|---|
| Block size `n` | 4 |
| Original length | 8 |
| Number of distinct blocks `k` | 4 |
| Max code length `maxLen` | 1 |
| Counts per length `count[1..maxLen]` | `4 * maxLen` |
| Raw block bytes `symbol_1..symbol_k` (in canonical order) | `kn` |

Example (`"ABRACAD"`, `n = 1`, `k = 5`, `maxLen = 3`, lengths `1, 3, 3, 3, 3`):
- **Current:** `[n=1] [origLen=7] [k=5] ['A', 1] ['B', 3] ['C', 3] ['D', 3] ['R', 3]`
- **Optimized:** `[n=1] [origLen=7] [k=5] [maxLen=3] [counts: 1, 0, 4] ['A'] ['B'] ['C'] ['D'] ['R']`

On decompression, `counts` expands back into `[1, 3, 3, 3, 3]` and pairs 1-to-1 with the symbols. For large `k` (e.g., `k = 10,000` with `maxLen = 20`), this shrinks the dictionary overhead from `10,000` length bytes down to `81` bytes (`1 + 4 * 20`).

### Complexity

With `N` the file size and `k` the number of distinct blocks, counting and encoding take expected O(N) time, building the tree O(k log k), and canonical sorting O(nk log k) in the worst case. Decompression is linear in the number of encoded bits plus the output size. Memory use is O(nk).

## Experiments

**Setup:** 16 GB RAM, SSD, Windows 11, Java 25.0.4.1 (LTS), `-Xmx4g`. 7-Zip 26.06 (x64) with default settings (7z, LZMA2, Normal).

Ratio = compressed size / original size (lower is better). Our times come from a single JUnit run, so they are approximate. 7-Zip times were measured with `Measure-Command`.

### gbbct10_old.seq (496,612,972 bytes)

| Method | Compressed (bytes) | Ratio | Comp. (ms) | Decomp. (ms) |
|---|---:|---:|---:|---:|
| n = 1 | 251,609,352 | 0.5067 | 6,110 | 14,155 |
| n = 2 | 208,471,356 | 0.4198 | 11,483 | 9,340 |
| n = 3 | 186,643,617 | 0.3758 | 9,840 | 6,899 |
| n = 4 | 175,032,684 | **0.3525** | 14,072 | 6,644 |
| n = 5 | 181,677,255 | 0.3658 | 22,015 | 7,228 |
| 7-Zip | 115,792,346 | 0.2332 | 153,882 | 3,274 |

### Greedy Algorithms Lecture PDF (726,100 bytes)

| Method | Compressed (bytes) | Ratio | Comp. (ms) | Decomp. (ms) |
|---|---:|---:|---:|---:|
| n = 1 | 685,951 | **0.9447** | 51 | 33 |
| n = 2 | 815,182 | 1.1227 | 374 | 35 |
| n = 3 | 1,129,959 | 1.5562 | 304 | 47 |
| n = 4 | 1,010,196 | 1.3913 | 163 | 26 |
| n = 5 | 899,408 | 1.2387 | 122 | 21 |
| 7-Zip | 509,537 | 0.7017 | 79 | 48 |

### Optimization for n = 1

There are only 256 possible blocks, so the hash map was replaced by an array indexed by the byte value. Output sizes are unchanged.

| File | Compression before (ms) | After (ms) | Speedup |
|---|---:|---:|---:|
| gbbct10_old.seq | 18,261 | 6,110 | 3.0x |

## Discussion

**Effect of n.** For the sequence file, the ratio improves up to n = 4 (about 2.82 bits per input byte), then worsens at n = 5. A larger `n` lets one code cover bytes that often appear together, but also increases the number of distinct blocks, which enlarges the header. The loss at n = 5 is likely due to this cost and to block alignment.

For the PDF, only n = 1 reduces the size. At n = 3 there are 242,034 blocks, so the data needs at most about 545 KB, which means at least 585 KB of the 1,130 KB output is header. The ratio falls again for n = 4 and 5, probably because there are fewer blocks and so fewer dictionary entries.

**Why the files differ.** The sequence file is text with very uneven byte frequencies. PDFs usually hold mostly compressed streams, whose bytes are close to uniform: at n = 1 the PDF needs about 7.56 bits per byte, against 4.05 for the sequence file.

**Comparison with 7-Zip.** 7-Zip's output is about 34% smaller than our best on the sequence file and 26% smaller on the PDF. LZMA2 replaces repeated sequences with references and uses context-based range coding, while our method only uses the frequency of fixed, aligned blocks. On the sequence file 7-Zip took about 10.9 times longer to compress (153.9 s against 14.1 s at n = 4) but decompressed faster (3.3 s against 6.6 s), likely because our decoder works one bit at a time.

## Conclusion

The best block size was n = 4 for the sequence file and n = 1 for the PDF, so the best `n` depends on the data. A larger block helps only when the savings in the encoded data exceed the cost of the dictionary.