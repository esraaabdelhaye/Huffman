package data_structures;

public final class Node {

    public final long frequency;
    public final BlockMap.Entry entry;   // leaves only
    public final Node left;
    public final Node right;
    public int depth;

    public Node(BlockMap.Entry entry) {
        this.frequency = entry.freq;
        this.entry = entry;
        this.left = null;
        this.right = null;
    }

    public Node(Node left, Node right) {
        this.frequency = left.frequency + right.frequency;
        this.entry = null;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return entry != null;
    }
}