package com.dsa.phase4.heap;

import java.util.PriorityQueue;

/**
 * LeetCode 295: Find Median from Data Stream
 * <p>
 * Problem:
 * Design a data structure that supports adding integers to a data stream
 * and finding the median of all elements added so far.
 * <p>
 * The median is:
 * - The middle element when the total number of elements is odd.
 * - The average of the two middle elements when the total number
 * of elements is even.
 * <p>
 * Approach: Two Heaps (Min Heap + Max Heap)
 * <p>
 * We maintain two heaps:
 * <p>
 * 1. maxHeap:
 * Stores the smaller half of the numbers.
 * Since it is a max heap, its root contains the largest element
 * from the smaller half.
 * <p>
 * 2. minHeap:
 * Stores the larger half of the numbers.
 * Since it is a min heap, its root contains the smallest element
 * from the larger half.
 * <p>
 * This allows us to access the two middle elements in O(1) time.
 * <p>
 * Time Complexity:
 * - addNum(): O(log n)
 * - findMedian(): O(1)
 * <p>
 * Space Complexity: O(n)
 */
public class FindMedianFromDataStream {

}

class MedianFinder {

    private PriorityQueue<Integer> minHeap;
    private PriorityQueue<Integer> maxHeap;

    public MedianFinder() {

        // Min Heap: Stores the larger half of the numbers.
        // The smallest element in this half stays at the root.
        minHeap = new PriorityQueue<>();

        // Max Heap: Stores the smaller half of the numbers.
        // The largest element in this half stays at the root.
        maxHeap = new PriorityQueue<>((a, b) -> b - a);
    }

    /**
     * Adds a new number to the data stream.
     * <p>
     * Step 1: Decide which heap should receive the number.
     * Step 2: Rebalance the heaps if their sizes differ by more than one.
     * <p>
     * Time Complexity: O(log n)
     */
    public void addNum(int num) {

        // If maxHeap is empty, insert the first element into it.
        if (maxHeap.isEmpty()) {
            maxHeap.add(num);
            return;
        }

        // If the new number is greater than or equal to the largest
        // element in the smaller half, it belongs in the larger half.
        if (maxHeap.peek() <= num) {
            maxHeap.add(num);
        } else {
            // Otherwise, it belongs in the smaller half.
            minHeap.add(num);
        }

        // Step 2: Rebalance the heaps.
        //
        // If maxHeap has more than one extra element,
        // move its largest element to minHeap.
        if (maxHeap.size() > minHeap.size()
                && maxHeap.size() - minHeap.size() > 1) {
            minHeap.add(maxHeap.poll());
        }

        // If minHeap has more than one extra element,
        // move its smallest element to maxHeap.
        if (maxHeap.size() < minHeap.size()
                && minHeap.size() - maxHeap.size() > 1) {
            maxHeap.add(minHeap.poll());
        }
    }

    /**
     * Returns the median of all numbers added so far.
     * <p>
     * There are three possible scenarios:
     * <p>
     * 1. maxHeap has more elements:
     * Its root is the median.
     * <p>
     * 2. minHeap has more elements:
     * Its root is the median.
     * <p>
     * 3. Both heaps have equal elements:
     * The median is the average of their roots.
     * <p>
     * Time Complexity: O(1)
     */
    public double findMedian() {

        // Odd number of elements: maxHeap contains the extra element.
        if (maxHeap.size() > minHeap.size()) {
            return (double) maxHeap.peek();
        }

        // Odd number of elements: minHeap contains the extra element.
        else if (minHeap.size() > maxHeap.size()) {
            return (double) minHeap.peek();
        }

        // Even number of elements:
        // The median is the average of the largest element
        // in the smaller half and the smallest element
        // in the larger half.
        return (double) (maxHeap.peek() + minHeap.peek()) / 2.0;
    }
}
