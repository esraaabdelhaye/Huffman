package data_structures;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * File header layout:
 *   n                 1 byte    #bytes per symbol
 *   originalLength    8 bytes   length of the original file in bytes
 *   distinct          4 bytes   number of symbols that follow
 *   per symbol, in canonical order:
 *                     n bytes   the symbol's raw bytes (last block zero-padded)
 *                     1 byte    its Huffman code length
 */
public record Header(int n, long originalLength, List<byte[]> symbols, int[] codeLengths) {
    public static final int MAX_CODE_LENGTH = 62;

    public static void write(DataOutputStream out, int n, long originalLength,
                             List<BlockMap.Entry> entries) throws IOException {
        if (n < 1 || n > 255) {
            throw new IllegalArgumentException("n must be in range 1..255, got: " + n);
        }
        out.writeByte(n);
        out.writeLong(originalLength);
        out.writeInt(entries.size());
        for (BlockMap.Entry e : entries) {
            out.write(e.symbol);
            out.writeByte(e.codeLength);
        }
    }

    public static Header read(DataInputStream in) throws IOException {
        int n = in.readUnsignedByte();
        long originalLength = in.readLong();
        int distinct = in.readInt();
        if (n < 1 || originalLength < 0 || distinct < 0) throw new IOException("corrupt file header");

        List<byte[]> symbols = new ArrayList<>(Math.min(distinct, 1 << 16));
        int[] lengths = new int[Math.min(distinct, 1 << 16)];
        int prev = 1;
        for (int i = 0; i < distinct; i++) {
            byte[] symbol = new byte[n];
            in.readFully(symbol);
            int len = in.readUnsignedByte();
            if (len < prev || len > MAX_CODE_LENGTH) {
                throw new IOException("corrupt file: invalid code length " + len);
            }
            if (i == lengths.length) {
                lengths = Arrays.copyOf(lengths, (int) Math.min(distinct, 2L * i));
            }
            symbols.add(symbol);
            lengths[i] = prev = len;
        }
        return new Header(n, originalLength, symbols, lengths);
    }
}