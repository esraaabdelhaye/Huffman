package in_out;

import java.io.IOException;
import java.io.InputStream;

public class BitReader {

    private static final int BUFFER_SIZE = 65536;   //64KB

    private final InputStream in;
    private final byte[] buffer = new byte[BUFFER_SIZE];
    private int bufferLen = 0;
    private int bufferPos = 0;
    private int currentByte = 0;
    private int bitsLeft = 0;

    public BitReader(InputStream in) {
        this.in = in;
    }

    public int readBit() throws IOException {
        if (bitsLeft == 0) {
            if (bufferPos == bufferLen) {
                bufferLen = in.read(buffer, 0, BUFFER_SIZE);
                bufferPos = 0;
                if (bufferLen <= 0) {
                    bufferLen = 0;
                    return -1;
                }
            }
            currentByte = buffer[bufferPos++] & 0xFF;
            bitsLeft = 8;
        }
        bitsLeft--;
        return (currentByte >>> bitsLeft) & 1;
    }
}
