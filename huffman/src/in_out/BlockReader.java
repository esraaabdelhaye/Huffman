package in_out;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class BlockReader implements AutoCloseable {

    @FunctionalInterface
    public interface BlockHandler {
        void accept(byte[] data, int off) throws IOException;
    }

    private static final int CHUNK_SIZE = 65536; // 64 KB

    private final InputStream in;
    private final int n;
    private final byte[] buffer;

    public BlockReader(Path path, int n) throws IOException {
        this.n = n;
        this.buffer = new byte[Math.max(1, CHUNK_SIZE / n) * n];
        this.in = Files.newInputStream(path);
    }

    public void forEachBlock(BlockHandler handler) throws IOException {
        int read;
        while ((read = in.readNBytes(buffer, 0, buffer.length)) > 0) {
            int padded = (read + n - 1) / n * n;          // only differs for the last chunk
            Arrays.fill(buffer, read, padded, (byte) 0);
            for (int off = 0; off < padded; off += n) {
                handler.accept(buffer, off);
            }
        }
    }

    @Override
    public void close() throws IOException {
        in.close();
    }
}