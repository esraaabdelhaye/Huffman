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
    private final Entry[] singleByteEntries;
    private int singleByteCount;
    private final Map<ByteBuffer, Entry> entries;
    private ByteBuffer probe;

    public BlockMap(int n) {
        this.n = n;
        if (n == 1) {
            this.singleByteEntries = new Entry[256];
            this.entries = null;
        } else {
            this.singleByteEntries = null;
            this.entries = new HashMap<>();
        }
    }

    public void add(byte[] data, int off) {
        if (n == 1) {
            int b = data[off] & 0xFF;
            Entry e = singleByteEntries[b];
            if (e == null) {
                e = new Entry(new byte[]{data[off]});
                singleByteEntries[b] = e;
                singleByteCount++;
            }
            e.freq++;
            return;
        }

        Entry e = find(data, off);
        if (e == null) {
            byte[] copy = Arrays.copyOfRange(data, off, off + n);
            e = new Entry(copy);
            entries.put(ByteBuffer.wrap(copy), e);
        }
        e.freq++;
    }

    public Entry find(byte[] data, int off) {
        if (n == 1) {
            return singleByteEntries[data[off] & 0xFF];
        }

        if (probe == null || probe.array() != data) {
            probe = ByteBuffer.wrap(data);
        }
        probe.clear();
        probe.position(off);
        probe.limit(off + n);
        return entries.get(probe);
    }

    public List<Entry> entries() {
        if (n == 1) {
            List<Entry> result = new ArrayList<>(singleByteCount);
            for (Entry e : singleByteEntries) {
                if (e != null) {
                    result.add(e);
                }
            }
            return result;
        }

        return new ArrayList<>(entries.values());
    }
}