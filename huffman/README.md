# Huffman File Compressor

CSE321 Analysis and Design of Algorithms, Assignment 2, Part 2
Esraa Abdelhay Mohamed (ID: 23010276)

Compresses and decompresses any file using canonical Huffman coding, treating each block of `n` bytes as one symbol.

## How to Run

Requires Java 21 or newer. `n` must be between 1 and 255. Run from the folder that contains the jar (PowerShell).

```powershell
# compress
java -jar huffman_23010276.jar c "C:\full\path\abc.exe" 2

# decompress
java -jar huffman_23010276.jar d "C:\full\path\23010276.2.abc.exe.hc"
```

| Mode | Output (same folder as the input) | Prints |
|---|---|---|
| Compress | `23010276.<n>.abc.exe.hc` | sizes, ratio, time |
| Decompress | `extracted.abc.exe` | time |

For large files or large `n`, give Java more memory: `java -Xmx4g -jar ...`

## Build the Jar

From `huffman/src`:

```powershell
Remove-Item ..\build -Recurse -Force -ErrorAction SilentlyContinue
javac --release 21 -d ..\build HuffmanMain.java
Copy-Item HuffmanMain.java, Compressor.java, Decompressor.java -Destination ..\build
Copy-Item data_structures, in_out, utils -Destination ..\build -Recurse -Force
jar --create --file ..\huffman_23010276.jar --main-class HuffmanMain -C ..\build .
```

## Implementation

Compression reads the input twice, in chunks of about 64 KB:

1. Count the frequency of every distinct block using a hash map.
2. Build the Huffman tree with a priority queue to get each code length.
3. Assign canonical codes by sorting on (code length, block bytes).
4. Write the header, then replace every block by its code.

The last block is zero-padded if the file size is not divisible by `n`. The original length is stored, so the padding is removed on decompression.

### Compressed File Format

| Field | Size (bytes) |
|---|---|
| Block size `n` | 1 |
| Original length | 8 |
| Number of distinct blocks `k` | 4 |
| For each block: its bytes and code length | `k(n+1)` |
| Encoded data (padded to a whole byte) | variable |

Only code lengths are stored; the decompressor rebuilds the canonical codes.

### Complexity

With `N` the file size and `k` the number of distinct blocks, counting and encoding take expected O(N) time, building the tree O(k log k), and canonical sorting O(nk log k) in the worst case. Decompression is linear in the number of encoded bits plus the output size. Memory use is O(nk).

## Experiments

**Setup:** 16 GB RAM, SSD, Windows 11, Java 25.0.4.1 (LTS), `-Xmx4g`. 7-Zip 26.06 (x64) with default settings (7z, LZMA2, Normal).

Ratio = compressed size / original size (lower is better). Our times come from a single JUnit run, so they are approximate. 7-Zip times were measured with `Measure-Command`.

### gbbct10_old.seq (496,612,972 bytes)

| Method | Compressed (bytes) | Ratio | Comp. (ms) | Decomp. (ms) |
|---|---:|---:|---:|---:|
| n = 1 | 251,609,349 | 0.5067 | 19,061 | 15,891 |
| n = 2 | 208,471,353 | 0.4198 | 9,719 | 9,816 |
| n = 3 | 186,643,614 | 0.3758 | 11,426 | 7,438 |
| n = 4 | 175,032,681 | **0.3525** | 14,598 | 6,461 |
| n = 5 | 181,677,252 | 0.3658 | 21,700 | 7,511 |
| 7-Zip | 115,792,346 | 0.2332 | 153,882 | 3,274 |

### Greedy Algorithms Lecture PDF (726,100 bytes)

| Method | Compressed (bytes) | Ratio | Comp. (ms) | Decomp. (ms) |
|---|---:|---:|---:|---:|
| n = 1 | 685,948 | **0.9447** | 72 | 28 |
| n = 2 | 815,179 | 1.1227 | 365 | 28 |
| n = 3 | 1,129,956 | 1.5562 | 267 | 41 |
| n = 4 | 1,010,193 | 1.3913 | 296 | 28 |
| n = 5 | 899,405 | 1.2387 | 152 | 19 |
| 7-Zip | 509,537 | 0.7017 | 79 | 48 |

## Discussion

**Effect of n.** For the sequence file, the ratio improves up to n = 4 (about 2.82 bits per input byte), then worsens at n = 5. A larger `n` lets one code cover bytes that often appear together, but also increases the number of distinct blocks, which enlarges the header. The loss at n = 5 is likely due to this cost and to block alignment.

For the PDF, only n = 1 reduces the size. At n = 3 there are 242,034 blocks, so the data needs at most about 545 KB, which means at least 585 KB of the 1,130 KB output is header. The ratio falls again for n = 4 and 5, probably because there are fewer blocks and so fewer dictionary entries.

**Why the files differ.** The sequence file is text with very uneven byte frequencies. PDFs usually hold mostly compressed streams, whose bytes are close to uniform: at n = 1 the PDF needs about 7.56 bits per byte, against 4.05 for the sequence file.

**Comparison with 7-Zip.** 7-Zip's output is about 34% smaller than our best on the sequence file and 26% smaller on the PDF. LZMA2 replaces repeated sequences with references and uses context-based range coding, while our method only uses the frequency of fixed, aligned blocks. On the sequence file 7-Zip took about 10.5 times longer to compress (153.9 s against 14.6 s at n = 4) but decompressed faster (3.3 s against 6.5 s), likely because our decoder works one bit at a time.

## Conclusion

The best block size was n = 4 for the sequence file and n = 1 for the PDF, so the best `n` depends on the data. A larger block helps only when the savings in the encoded data exceed the cost of the dictionary.