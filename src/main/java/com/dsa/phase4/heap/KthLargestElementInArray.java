package com.dsa.phase4.heap;

import java.util.PriorityQueue;

/**
 * LeetCode Problem 215: Kth Largest Element in an Array
 * <p>
 * Problem Link:
 * https://leetcode.com/problems/kth-largest-element-in-an-array/
 * <p>
 * Problem Statement:
 * Given an integer array nums and an integer k, return the kth
 * largest element in the array.
 * <p>
 * Solution Approach: Max Heap (PriorityQueue)
 * <p>
 * 1. Create a Max Heap using Java's PriorityQueue with a custom
 * comparator so that the largest element stays at the root.
 * <p>
 * 2. Iterate through the array and insert all elements into
 * the PriorityQueue using offer().
 * <p>
 * 3. Extract the maximum element from the heap k times using
 * poll(). Each extraction removes the current largest element.
 * <p>
 * 4. The kth extracted element is the kth largest element
 * in the original array.
 * <p>
 * Time Complexity: O(n log n + k log n)
 * Space Complexity: O(n)
 * <p>
 * where n is the number of elements in the array.
 */
public class KthLargestElementInArray {

    /**
     * Finds the kth largest element in the given array.
     *
     * @param nums input integer array
     * @param k    position of the largest element to find
     * @return kth largest element in the array
     */
    public int findKthLargest(int[] nums, int k) {

        /*
         * Step 1:
         *
         * Create a Max Heap using PriorityQueue.
         *
         * By default, Java's PriorityQueue implements a Min Heap.
         * The custom comparator reverses the natural ordering
         * so that the largest element stays at the root.
         */
        PriorityQueue<Integer> pq = new PriorityQueue<>(
                (a, b) -> Integer.compare(b, a)
        );

        /*
         * Step 2:
         *
         * Insert all array elements into the Max Heap.
         */
        for (int num : nums) {
            pq.offer(num);
        }

        int ans = 0;

        /*
         * Step 3:
         *
         * Extract the maximum element k times.
         *
         * Each poll() removes the largest element currently
         * present in the heap.
         */
        for (int i = 0; i < k; i++) {
            ans = pq.poll();
        }

        /*
         * Step 4:
         *
         * Return the kth extracted maximum element.
         */
        return ans;
    }
}
