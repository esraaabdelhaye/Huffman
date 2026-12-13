import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class HuffmanTest {

    Path dir;
    @BeforeEach
    void setUp() throws IOException {
        Path baseDir = Path.of("D:\\junit-temp");
        Files.createDirectories(baseDir);
        dir = Files.createTempDirectory(baseDir, "huffman-");
    }

    @AfterEach
    void tearDown() throws IOException {
        if (dir != null && Files.exists(dir)) {
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
            }
        }
    }

    private void roundTrip(Path original, int n) throws IOException {
        Path compressed = dir.resolve("data.hc");
        Path restored = dir.resolve("restored");

        long start = System.nanoTime();
        Compressor.compress(original, compressed, n);
        long compMs = (System.nanoTime() - start) / 1_000_000;

        start = System.nanoTime();
        Decompressor.decompress(compressed, restored);
        long decompMs = (System.nanoTime() - start) / 1_000_000;

        long size = Files.size(original);
        long compSize = Files.size(compressed);
        String ratio = size == 0 ? "n/a" : String.format("%.4f", (double) compSize / size);

        System.out.printf("%s | n=%d | %d -> %d bytes | ratio %s | comp %d ms | decomp %d ms%n",
                original.getFileName(), n, size, compSize, ratio, compMs, decompMs);

        assertEquals(-1, Files.mismatch(original, restored), "files differ, n = " + n);
    }

    @ParameterizedTest
    @CsvSource({
            "gbbct10_old.seq, 1",
            "gbbct10_old.seq, 2",
            "gbbct10_old.seq, 3",
            "gbbct10_old.seq, 4",
            "gbbct10_old.seq, 5",
            "gbbct10.seq, 1",
            "gbbct10.seq, 2",
            "gbbct10.seq, 3",
            "gbbct10.seq, 4",
            "gbbct10.seq, 5",
            "Algorithms - Lectures 7 (Greedy algorithms).pdf, 1",
            "Algorithms - Lectures 7 (Greedy algorithms).pdf, 2",
            "Algorithms - Lectures 7 (Greedy algorithms).pdf, 3",
            "Algorithms - Lectures 7 (Greedy algorithms).pdf, 4",
            "Algorithms - Lectures 7 (Greedy algorithms).pdf, 5"
    })
    void labFiles(String name, int n) throws IOException {
        Path file = Path.of("huffman", "test_files", name);
        assumeTrue(Files.exists(file), "missing " + file.toAbsolutePath());
        roundTrip(file, n);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 9, 70_000})
    void randomData(int size) throws IOException {
        byte[] bytes = new byte[size];
        new Random(1).nextBytes(bytes);
        Path file = Files.write(dir.resolve("input"), bytes);
        for (int n : new int[]{1, 2, 3, 5, 255}) roundTrip(file, n);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 5})
    void oneRepeatedByte(int n) throws IOException {
        Path file = Files.write(dir.resolve("input"), "a".repeat(1001).getBytes());
        roundTrip(file, n);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 5, 255})
    void emptyFile(int n) throws IOException {
        Path file = Files.write(dir.resolve("empty"), new byte[0]);
        roundTrip(file, n);
    }
}