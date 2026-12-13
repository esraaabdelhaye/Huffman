package data_structures;

import java.nio.ByteBuffer;
import java.util.*;

public final class BlockMap {

    public static final class Entry {
        public final byte[] symbol;
        public long freq;
        public long code;
        public int codeLength;

        private Entry(byte[] symbol) {
            this.symbol = symbol;
        }
    }

    private final int n;
    private final Map<ByteBuffer, Entry> entries = new HashMap<>();
    private ByteBuffer probe;

    public BlockMap(int n) {
        this.n = n;
    }

    public void add(byte[] data, int off) {
        Entry e = find(data, off);
        if (e == null) {
            byte[] copy = Arrays.copyOfRange(data, off, off + n);
            e = new Entry(copy);
            entries.put(ByteBuffer.wrap(copy), e);
        }
        e.freq++;
    }

    public Entry find(byte[] data, int off) {
        if (probe == null || probe.array() != data) probe = ByteBuffer.wrap(data);
        probe.clear();
        probe.position(off);
        probe.limit(off + n);
        return entries.get(probe);
    }

    public List<Entry> entries() {
        return entries.values().stream().toList();
    }
}