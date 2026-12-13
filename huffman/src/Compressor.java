import data_structures.Header;
import in_out.BitWriter;
import in_out.BlockReader;
import data_structures.BlockMap;
import utils.Builder;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Compressor {

    private static final int BUFFER_SIZE = 65536; // 64 KB

    public static void compress(Path in, Path out, int n) throws IOException {
        long originalLength = Files.size(in);
        n = (int) Math.min(n, Math.max(1, originalLength));
        BlockMap blocks = new BlockMap(n);
        try (BlockReader reader = new BlockReader(in, n)) {
            reader.forEachBlock(blocks::add);
        }

        List<BlockMap.Entry> ordered = Builder.assignCodes(blocks.entries());

        try (DataOutputStream dataOut = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(out), BUFFER_SIZE))) {
            Header.write(dataOut, n, originalLength, ordered);

            // replace every block by its code
            try (BitWriter bits = new BitWriter(dataOut); BlockReader reader = new BlockReader(in, n)) {
                reader.forEachBlock((data, off) -> {
                    BlockMap.Entry entry = blocks.find(data, off);
                    if (entry == null) throw new IOException("File changed during compression");
                    bits.writeBits(entry.code, entry.codeLength);
                });
            }
        }
    }
}