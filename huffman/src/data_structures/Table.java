package data_structures;

import in_out.BitReader;

import java.io.IOException;

public final class Table {
    private final int maxLength;
    private final long[] firstCode;
    private final int[] count;
    private final int[] offset;
    private final byte[][] symbols;

    public Table(Header header) {
        symbols = header.symbols().toArray(new byte[0][]);
        int[] lengths = header.codeLengths();
        maxLength = lengths[symbols.length - 1];
        firstCode = new long[maxLength + 1];
        count = new int[maxLength + 1];
        offset = new int[maxLength + 1];

        long code = 0;
        int prevLength = lengths[0];
        for (int i = 0; i < symbols.length; i++) {
            int length = lengths[i];
            code <<= (length - prevLength);
            prevLength = length;
            if (count[length] == 0) {
                firstCode[length] = code;
                offset[length] = i;
            }
            count[length]++;
            code++;
        }
    }

    public byte[] readSymbol(BitReader bits) throws IOException {
        long code = 0;
        for (int length = 1; length <= maxLength; length++) {
            int bit = bits.readBit();
            if (bit < 0) {
                throw new IOException("corrupt file: unexpected end of data");
            }
            code = (code << 1) | bit;
            long index = code - firstCode[length];
            if (index >= 0 && index < count[length]) {
                return symbols[offset[length] + (int) index];
            }
        }
        throw new IOException("corrupt file: invalid Huffman code");
    }
}
