import utils.ArgsParser;
import utils.ArgsParser.ParsedArgs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class HuffmanMain {
    static final String ID = "23010276";

    public static void main(String[] args) {
        try {
            ParsedArgs parsed = ArgsParser.parse(args);
            switch (parsed.mode()) {
                case COMPRESS -> compress(parsed.input(), parsed.n());
                case DECOMPRESS -> decompress(parsed.input());
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: n must be an integer");
            showHowToUse();
            System.exit(1);
        } catch (IllegalArgumentException e) {
            if ("Invalid arguments".equals(e.getMessage())) {
                showHowToUse();
            } else {
                System.err.println("Error: " + e.getMessage());
            }
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void compress(Path in, int n) throws IOException {
        Path out = ArgsParser.resolveCompressedPath(in, ID, n);
        long start = System.nanoTime();
        Compressor.compress(in, out, n);
        long compTime = (System.nanoTime() - start) / 1_000_000;
        showCompInfo(in, out, compTime);
    }

    private static void decompress(Path in) throws IOException {
        Path out = ArgsParser.resolveDecompressedPath(in, ID);
        long start = System.nanoTime();
        Decompressor.decompress(in, out);
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Decompression time: " + millis + " ms");
    }

    private static void showCompInfo(Path in, Path out, long compTime) throws IOException {
        long original = Files.size(in);
        long compressed = Files.size(out);
        System.out.println("Original size: " + original + " bytes");
        System.out.println("Compressed size: " + compressed + " bytes");
        if (original > 0) {
            System.out.printf("Compression ratio: %.4f%n", (double) compressed / original);
        } else {
            System.out.println("Compression ratio: n/a (empty file)");
        }
        System.out.println("Compression time: " + compTime + " ms");
    }

    private static void showHowToUse() {
        System.err.println("Instructions:");
        System.err.println("  java -jar huffman_<id>.jar c absolute_path_to_input_file n");
        System.err.println("  java -jar huffman_<id>.jar d absolute_path_to_input_file");
    }
}
