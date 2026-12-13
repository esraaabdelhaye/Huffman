import data_structures.Table;
import data_structures.Header;
import in_out.BitReader;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Decompressor {

    private static final int BUFFER_SIZE = 65536;
    public static void decompress(Path in, Path out) throws IOException {
        try (DataInputStream dataIn = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(in), BUFFER_SIZE));
             BufferedOutputStream fileOut = new BufferedOutputStream(Files.newOutputStream(out), BUFFER_SIZE)) {

            Header header = Header.read(dataIn);
            long remaining = header.originalLength();
            if (remaining == 0) return;

            if (header.symbols().isEmpty()) {
                throw new IOException("corrupt file: no symbols but non-empty content");
            }

            Table table = new Table(header);
            BitReader bits = new BitReader(dataIn);

            while (remaining > 0) {
                byte[] symbol = table.readSymbol(bits);
                int toWrite = (int) Math.min(header.n(), remaining);
                fileOut.write(symbol, 0, toWrite);
                remaining -= toWrite;
            }
        }
    }

}