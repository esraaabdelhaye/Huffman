package utils;

import data_structures.BlockMap;
import data_structures.Header;
import data_structures.Node;

import java.util.*;

public final class Builder {

    public static List<BlockMap.Entry> assignCodes(List<BlockMap.Entry> entries) {
        List<BlockMap.Entry> list = new ArrayList<>(entries);
        if (list.isEmpty()) return list;

        setCodeLengths(list);
        list.sort((a, b) -> a.codeLength != b.codeLength
                ? Integer.compare(a.codeLength, b.codeLength)
                : Arrays.compareUnsigned(a.symbol, b.symbol));

        long code = 0;
        int prevLength = list.getFirst().codeLength;
        for (BlockMap.Entry e : list) {
            code <<= (e.codeLength - prevLength);
            e.code = code;
            code++;
            prevLength = e.codeLength;
        }
        return list;
    }

    private static void setCodeLengths(List<BlockMap.Entry> list) {
        if (list.size() == 1) {
            list.getFirst().codeLength = 1;
            return;
        }
        PriorityQueue<Node> queue = new PriorityQueue<>(list.size(), Comparator.comparingLong((Node node) -> node.frequency));
        for (BlockMap.Entry e : list) queue.add(new Node(e));
        while (queue.size() > 1) queue.add(new Node(queue.poll(), queue.poll()));

        Deque<Node> stack = new ArrayDeque<>();
        stack.push(queue.poll());
        while (!stack.isEmpty()) {
            Node node = stack.pop();
            if (node.isLeaf()) {
                if (node.depth > Header.MAX_CODE_LENGTH)
                    throw new IllegalStateException("Code too long: " + node.depth);
                node.entry.codeLength = node.depth;
            } else {
                node.left.depth = node.right.depth = node.depth + 1;
                stack.push(node.left);
                stack.push(node.right);
            }
        }
    }
}