package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class FibonacciHeap {

    public static class OperationStats {
        private long timeNanos;
        private long iterations;

        private void reset() {
            this.timeNanos = 0;
            this.iterations = 0;
        }

        private void incrementIterations() {
            this.iterations++;
        }

        private void setTimeNanos(long timeNanos) {
            this.timeNanos = timeNanos;
        }

        public long getTimeNanos() {
            return timeNanos;
        }

        public double getTimeMillis() {
            return timeNanos / 1_000_000.0;
        }

        public long getIterations() {
            return iterations;
        }

        @Override
        public String toString() {
            return "OperationStats{" +
                    "timeNanos=" + timeNanos +
                    ", timeMillis=" + getTimeMillis() +
                    ", iterations=" + iterations +
                    '}';
        }
    }

    public static class Node {
        private int key;
        private Node parent;
        private Node child;
        private Node left;
        private Node right;
        private int degree;
        private boolean mark;

        private Node(int key) {
            this.key = key;
            this.left = this;
            this.right = this;
        }

        public int getKey() {
            return key;
        }

        @Override
        public String toString() {
            return String.valueOf(key);
        }
    }

    private Node min;
    private int size;
    private final OperationStats lastInsertStats = new OperationStats();
    private final OperationStats lastDeleteStats = new OperationStats();
    private final OperationStats lastFindStats = new OperationStats();
    private OperationStats activeStats;

    public FibonacciHeap() {
        this.min = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return min == null;
    }

    public int size() {
        return size;
    }

    public OperationStats getLastInsertStats() {
        return lastInsertStats;
    }

    public OperationStats getLastDeleteStats() {
        return lastDeleteStats;
    }

    public OperationStats getLastFindStats() {
        return lastFindStats;
    }

    public int minimum() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }

        return min.key;
    }

    public Node minimumNode() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }

        return min;
    }

    public Node insert(int key) {
        beginStats(lastInsertStats);
        long start = System.nanoTime();

        try {
            Node node = new Node(key);

            if (min == null) {
                min = node;
            } else {
                addToRootList(node);

                if (node.key < min.key) {
                    min = node;
                }
            }

            size++;
            return node;
        } finally {
            finishStats(lastInsertStats, start);
        }
    }

    public Node find(int key) {
        beginStats(lastFindStats);
        long start = System.nanoTime();

        try {
            if (min == null) {
                return null;
            }

            for (Node root : collectCircularList(min)) {
                Node found = findInTree(root, key);

                if (


                        found != null) {
                    return found;
                }
            }

            return null;
        } finally {
            finishStats(lastFindStats, start);
        }
    }

    private Node findInTree(Node node, int key) {
        countIteration();

        if (node.key > key) {
            return null;
        }

        if (node.key == key) {
            return node;
        }

        if (node.child != null) {
            for (Node child : collectCircularList(node.child)) {
                Node found = findInTree(child, key);

                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    public void meld(FibonacciHeap other) {
        if (other == null || other.isEmpty()) {
            return;
        }

        if (this.isEmpty()) {
            this.min = other.min;
            this.size = other.size;
        } else {
            concatenateRootLists(this.min, other.min);

            if (other.min.key < this.min.key) {
                this.min = other.min;
            }

            this.size += other.size;
        }

        other.min = null;
        other.size = 0;
    }

    public int extractMin() {
        Node z = extractMinNode();

        if (z == null) {
            throw new NoSuchElementException("Heap is empty");
        }

        return z.key;
    }

    public Node extractMinNode() {
        Node z = min;

        if (z == null) {
            return null;
        }

        if (z.child != null) {
            List<Node> children = collectCircularList(z.child);

            for (Node child : children) {
                countIteration();

                removeFromList(child);
                addToRootList(child);
                child.parent = null;
                child.mark = false;
            }

            z.child = null;
            z.degree = 0;
        }

        if (z.right == z) {
            min = null;
        } else {
            Node nextRoot = z.right;
            removeFromList(z);
            min = nextRoot;
            consolidate();
        }

        size--;

        z.left = z;
        z.right = z;
        z.parent = null;
        z.child = null;
        z.mark = false;

        return z;
    }

    public void decreaseKey(Node x, int newKey) {
        if (x == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        if (newKey > x.key) {
            throw new IllegalArgumentException("New key is greater than current key");
        }

        x.key = newKey;

        Node y = x.parent;

        if (y != null && x.key < y.key) {
            cut(x, y);
            cascadingCut(y);
        }

        if (x.key < min.key) {
            min = x;
        }
    }

    public void delete(Node x) {
        beginStats(lastDeleteStats);
        long start = System.nanoTime();

        try {
            if (x == null) {
                throw new IllegalArgumentException("Node cannot be null");
            }

            Node parent = x.parent;

            if (parent != null) {
                cut(x, parent);
                cascadingCut(parent);
            }

            min = x;
            extractMinNode();
        } finally {
            finishStats(lastDeleteStats, start);
        }
    }

    private void consolidate() {
        List<Node> roots = collectCircularList(min);


        List<Node> degreeTable = new ArrayList<>();

        for (Node w : roots) {
            countIteration();

            Node x = w;
            int d = x.degree;

            ensureSize(degreeTable, d + 1);

            while (degreeTable.get(d) != null) {
                countIteration();

                Node y = degreeTable.get(d);

                if (x.key > y.key) {
                    Node temp = x;
                    x = y;
                    y = temp;
                }

                link(y, x);

                degreeTable.set(d, null);
                d++;

                ensureSize(degreeTable, d + 1);
            }

            degreeTable.set(d, x);
        }

        min = null;

        for (Node node : degreeTable) {
            countIteration();

            if (node != null) {
                node.left = node;
                node.right = node;

                if (min == null) {
                    min = node;
                } else {
                    addToRootList(node);

                    if (node.key < min.key) {
                        min = node;
                    }
                }
            }
        }
    }

    private void link(Node y, Node x) {
        removeFromList(y);

        y.parent = x;
        y.mark = false;

        if (x.child == null) {
            x.child = y;
            y.left = y;
            y.right = y;
        } else {
            addToCircularList(x.child, y);
        }

        x.degree++;
    }

    private void cut(Node x, Node y) {
        countIteration();

        if (x.right == x) {
            y.child = null;
        } else {
            if (y.child == x) {
                y.child = x.right;
            }

            removeFromList(x);
        }

        y.degree--;

        addToRootList(x);

        x.parent = null;
        x.mark = false;
    }

    private void cascadingCut(Node y) {
        countIteration();

        Node z = y.parent;

        if (z != null) {
            if (!y.mark) {
                y.mark = true;
            } else {
                cut(y, z);
                cascadingCut(z);
            }
        }
    }

    private void addToRootList(Node node) {
        addToCircularList(min, node);
        node.parent = null;
    }

    private void addToCircularList(Node existing, Node node) {
        node.left = existing;
        node.right = existing.right;

        existing.right.left = node;
        existing.right = node;
    }

    private void removeFromList(Node node) {
        node.left.right = node.right;
        node.right.left = node.left;

        node.left = node;
        node.right = node;
    }

    private void concatenateRootLists(Node a, Node b) {
        Node aRight = a.right;
        Node bLeft = b.left;

        a.right = b;
        b.left = a;

        aRight.left = bLeft;
        bLeft.right = aRight;
    }

    private List<Node> collectCircularList(Node start) {
        List<Node> result = new ArrayList<>();

        if (start == null) {
            return result;
        }

        Node current = start;

        do {
            countIteration();

            result.add(current);
            current = current.right;
        } while (current != start);

        return result;
    }

    private void ensureSize(List<Node> list, int size) {
        while (list.size() < size) {
            countIteration();
            list.add(null);
        }
    }

    private void beginStats(OperationStats stats) {
        stats.reset();
        activeStats = stats;
    }

    private void finishStats(OperationStats stats, long startTimeNanos) {
        stats.setTimeNanos(System.nanoTime() - startTimeNanos);
        activeStats = null;
    }

    private void countIteration() {
        if (activeStats != null) {
            activeStats.incrementIterations();
        }
    }
}