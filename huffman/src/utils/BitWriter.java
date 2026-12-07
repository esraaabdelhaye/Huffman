package utils;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Writes bits MSB-first. Bits are collected in a long and bytes in a small
 * array, so a whole code is written with a few shifts instead of one call per bit.
 * close() pads the last byte with zeros and flushes, but does not close the underlying stream.
 */
public class BitOutputStream implements AutoCloseable {

    private static final int BUFFER_SIZE = 8192;

    private final OutputStream out;
    private final byte[] buffer = new byte[BUFFER_SIZE];
    private int bufferPos = 0;
    private long bitBuffer = 0;
    private int bitCount = 0; // always < 8 between calls

    public BitOutputStream(OutputStream out) {
        this.out = out;
    }

    /** Writes the lowest {@code length} bits of {@code bits}, most significant first. */
    public void writeBits(long bits, int length) throws IOException {
        if (length < 0 || length > 63) {
            throw new IllegalArgumentException("length must be 0..63, got: " + length);
        }
        while (length > 0) {
            int chunk = Math.min(length, 32);
            long value = (bits >>> (length - chunk)) & ((1L << chunk) - 1);
            bitBuffer = (bitBuffer << chunk) | value;
            bitCount += chunk;
            length -= chunk;

            while (bitCount >= 8) {
                bitCount -= 8;
                writeByte((int) (bitBuffer >>> bitCount) & 0xFF);
            }
            bitBuffer &= (1L << bitCount) - 1;
        }
    }

    public void padByteWithZeroes() throws IOException {
        if (bitCount > 0) {
            writeByte((int) (bitBuffer << (8 - bitCount)) & 0xFF);
            bitBuffer = 0;
            bitCount = 0;
        }
    }

    private void writeByte(int b) throws IOException {
        if (bufferPos == BUFFER_SIZE) {
            flushBuffer();
        }
        buffer[bufferPos++] = (byte) b;
    }

    private void flushBuffer() throws IOException {
        out.write(buffer, 0, bufferPos);
        bufferPos = 0;
    }

    @Override
    public void close() throws IOException {
        padByteWithZeroes();
        flushBuffer();
        out.flush();
    }
}
