package org.example;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class Main {

    private static final int ARRAY_SIZE = 10_000;
    private static final int FIND_COUNT = 100;
    private static final int DELETE_COUNT = 1_000;

    private static final int MIN_VALUE = -100_000;
    private static final int MAX_VALUE = 100_000;

    public static void main(String[] args) {
        Random random = new Random();

        int[] values = generateRandomArray(ARRAY_SIZE, MIN_VALUE, MAX_VALUE, random);

        FibonacciHeap heap = new FibonacciHeap();

        FibonacciHeap.Node[] nodes = new FibonacciHeap.Node[ARRAY_SIZE];

        long[] insertTimes = new long[ARRAY_SIZE];
        long[] insertIterations = new long[ARRAY_SIZE];

        long[] findTimes = new long[FIND_COUNT];
        long[] findIterations = new long[FIND_COUNT];

        long[] deleteTimes = new long[DELETE_COUNT];
        long[] deleteIterations = new long[DELETE_COUNT];

        for (int i = 0; i < values.length; i++) {
            nodes[i] = heap.insert(values[i]);

            FibonacciHeap.OperationStats stats = heap.getLastInsertStats();

            insertTimes[i] = stats.getTimeNanos();
            insertIterations[i] = stats.getIterations();
        }

        int[] findIndices = chooseUniqueRandomIndices(ARRAY_SIZE, FIND_COUNT, random);

        for (int i = 0; i < FIND_COUNT; i++) {
            int index = findIndices[i];
            int key = values[index];

            FibonacciHeap.Node found = heap.find(key);

            FibonacciHeap.OperationStats stats = heap.getLastFindStats();

            findTimes[i] = stats.getTimeNanos();
            findIterations[i] = stats.getIterations();

            if (found == null) {
                System.out.println("Element not found: " + key);
            }
        }

        int[] deleteIndices = chooseUniqueRandomIndices(ARRAY_SIZE, DELETE_COUNT, random);

        for (int i = 0; i < DELETE_COUNT; i++) {
            int index = deleteIndices[i];

            heap.delete(nodes[index]);

            FibonacciHeap.OperationStats stats = heap.getLastDeleteStats();

            deleteTimes[i] = stats.getTimeNanos();
            deleteIterations[i] = stats.getIterations();
        }

        System.out.println("===== RESULTS =====");
        System.out.println();

        printResults("Insert", insertTimes, insertIterations);
        printResults("Search", findTimes, findIterations);
        printResults("Delete", deleteTimes, deleteIterations);
    }

    private static int[] generateRandomArray(int size, int minValue, int maxValue, Random random) {
        int[] array = new int[size];

        int bound = maxValue - minValue + 1;


        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(bound) + minValue;
        }

        return array;
    }

    private static int[] chooseUniqueRandomIndices(int arraySize, int count, Random random) {
        if (count > arraySize) {
            throw new IllegalArgumentException("count cannot be greater than arraySize");
        }

        Set<Integer> usedIndices = new HashSet<>();

        while (usedIndices.size() < count) {
            usedIndices.add(random.nextInt(arraySize));
        }

        int[] result = new int[count];

        int i = 0;
        for (int index : usedIndices) {
            result[i] = index;
            i++;
        }

        return result;
    }

    private static void printResults(String operationName, long[] times, long[] iterations) {
        long totalTime = sum(times);
        long totalIterations = sum(iterations);

        double averageTimeNanos = (double) totalTime / times.length;
        double averageTimeMillis = averageTimeNanos / 1_000_000.0;

        double averageIterations = (double) totalIterations / iterations.length;

        System.out.println(operationName + ":");
        System.out.println("Operations: " + times.length);
        System.out.println("All time, nanos: " + totalTime);
        System.out.println("Average time, nanos: " + averageTimeNanos);
        System.out.println("Average time, milis: " + averageTimeMillis);
        System.out.println("Iterations: " + totalIterations);
        System.out.println("Average iterations: " + averageIterations);
        System.out.println();
    }

    private static long sum(long[] array) {
        long result = 0;

        for (long value : array) {
            result += value;
        }

        return result;
    }
}