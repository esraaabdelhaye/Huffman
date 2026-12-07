package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class CompressionReader implements AutoCloseable {

    private static final int CHUNK_SIZE = 1 << 18;   // 256KB we read them from disk at once
    private final int BUFFER_SIZE;
    private final InputStream in;
    private final int n;
    private final byte[] buffer;
    private int length;

    public CompressionReader(Path path, int n) throws IOException {
        this.n = n;
        BUFFER_SIZE = (CHUNK_SIZE/n) * n;
        this.buffer = new byte[BUFFER_SIZE];
        this.in = Files.newInputStream(path);
    }

    public boolean next() throws IOException {
        int read = in.readNBytes(buffer, 0, BUFFER_SIZE);
        if (read == 0) {
            length = 0;
            return false;
        }
        int rem = read % n;
        if (rem != 0) { // only possible for the last chunk
            int padded = read + (n - rem);
            Arrays.fill(buffer, read, padded, (byte) 0);
            read = padded;
        }
        length = read;
        return true;
    }

    public byte[] data() {
        return buffer;
    }
    public int length() {return length;}

    @Override
    public void close() throws IOException {
        in.close();
    }
}
