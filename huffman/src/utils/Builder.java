package utils;

import datastructures.Node;
import datastructures.Symbol;
import datastructures.Tree;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class TreeBuilder {

    public static Tree buildTree(Map<Symbol, Integer> frequencyMap) {
        Tree tree = new Tree();
        tree.setFrequencyMap(frequencyMap);

        if (frequencyMap == null || frequencyMap.isEmpty()) {
            tree.setRoot(null);
            return tree;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(node -> node.frequency));

        for (Map.Entry<Symbol, Integer> entry : frequencyMap.entrySet()) {
            pq.add(new Node(entry.getValue(), entry.getKey(), null, null));
        }

        while (pq.size() > 1) {
            Node right = pq.poll();
            Node left = pq.poll();
            Node parent = new Node(left.frequency + right.frequency, null, left, right);
            pq.add(parent);
        }

        tree.setRoot(pq.poll());
        return tree;
    }


    public static Map<Symbol, String> buildEncodingMap(Tree tree) {
        Map<Symbol, String> encodingMap = new HashMap<>();
        if (tree == null || tree.getRoot() == null) {
            return encodingMap;
        }

        // If the tree has only a single distinct symbol, assign "0" so it has a valid non-empty code
        if (tree.getRoot().isLeaf()) {
            encodingMap.put(tree.getRoot().symbol, "0");
            return encodingMap;
        }

        buildEncodingMap(tree.getRoot(), encodingMap, "");
        return encodingMap;
    }

    private static void buildEncodingMap(Node current, Map<Symbol, String> encodingMap, String code) {
        if (current == null) {
            return;
        }

        if (current.isLeaf()) {
            encodingMap.put(current.symbol, code);
            return;
        }

        buildEncodingMap(current.right, encodingMap, code + "0");
        buildEncodingMap(current.left, encodingMap, code + "1");
    }
}