package utils;

import java.nio.file.Path;
import java.nio.file.Paths;

public class ArgsParser {

    public static final int MIN_N = 1;
    public static final int MAX_N = 255;

    public enum Mode {
        COMPRESS,
        DECOMPRESS
    }

    public record ParsedArgs(Mode mode, Path input, int n) {}

    public static ParsedArgs parse(String[] args) {
        if (args.length == 3 && args[0].equals("c")) {
            int n = parseBlockSize(args[2]);
            return new ParsedArgs(Mode.COMPRESS, Paths.get(args[1]), n);
        }
        if (args.length == 2 && args[0].equals("d")) {
            return new ParsedArgs(Mode.DECOMPRESS, Paths.get(args[1]), 0);
        }
        throw new IllegalArgumentException("Invalid arguments");
    }

    public static int parseBlockSize(String rawN) {
        int n = Integer.parseInt(rawN);
        if (n < MIN_N || n > MAX_N) {
            throw new IllegalArgumentException("n must be in range " + MIN_N + ".." + MAX_N + ", got: " + n);
        }
        return n;
    }

    public static Path resolveCompressedPath(Path input, String id, int n) {
        Path parent = getParentPath(input);
        String outName = id + "." + n + "." + input.getFileName() + ".hc";
        return parent.resolve(outName);
    }

    public static Path resolveDecompressedPath(Path input) {
        Path parent = getParentPath(input);
        String name = input.getFileName().toString();
        if (!name.endsWith(".hc")) {
            throw new IllegalArgumentException("Expected a .hc file, got: " + name);
        }
        return parent.resolve("extracted." + name.substring(0, name.length() - 3));
    }

    private static Path getParentPath(Path input) {
        Path parent = input.toAbsolutePath().getParent();
        if (parent == null) {
            throw new IllegalArgumentException("Cannot determine parent directory for: " + input);
        }
        return parent;
    }
}
