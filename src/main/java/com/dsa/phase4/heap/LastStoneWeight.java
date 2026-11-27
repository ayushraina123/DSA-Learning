package com.dsa.phase4.heap;

import java.util.PriorityQueue;

/**
 * LeetCode Problem 1046: Last Stone Weight
 * <p>
 * Problem Link:
 * https://leetcode.com/problems/last-stone-weight/
 * <p>
 * Problem Statement:
 * Given an array of stone weights, repeatedly smash the two
 * heaviest stones together.
 * <p>
 * If both stones have equal weight, both are destroyed.
 * If their weights differ, the smaller stone is destroyed
 * and the remaining stone gets the difference in weight.
 * <p>
 * Return the weight of the last remaining stone, or 0 if
 * no stones remain.
 * <p>
 * Solution Approach: Max Heap (PriorityQueue)
 * <p>
 * 1. Create a Max Heap using Java's PriorityQueue with a custom
 * comparator so that the heaviest stone stays at the root.
 * <p>
 * 2. Iterate through the stones array and insert all stone
 * weights into the Max Heap using offer().
 * <p>
 * 3. While the heap contains more than one stone:
 * - Extract the two heaviest stones using poll().
 * - If both stones have equal weight, both are destroyed.
 * - Otherwise, calculate their difference and insert the
 * remaining stone back into the heap.
 * <p>
 * 4. Once the smashing process is complete:
 * - If one stone remains, return its weight.
 * - If no stones remain, return 0.
 * <p>
 * Time Complexity: O(n log n)
 * Space Complexity: O(n)
 * <p>
 * where n is the number of stones.
 */
public class LastStoneWeight {

    /**
     * Simulates the process of smashing the two heaviest stones
     * until at most one stone remains.
     *
     * @param stones array containing the weights of stones
     * @return weight of the last remaining stone, or 0 if none remain
     */
    public int lastStoneWeight(int[] stones) {

        /*
         * Step 1:
         *
         * Create a Max Heap using PriorityQueue.
         *
         * By default, Java's PriorityQueue implements a Min Heap.
         * The custom comparator reverses the natural ordering
         * so that the heaviest stone stays at the root.
         */
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> b - a);

        /*
         * Step 2:
         *
         * Insert all stone weights into the Max Heap.
         */
        for (int stone : stones) {
            pq.offer(stone);
        }

        int first;
        int second;

        /*
         * Step 3:
         *
         * Continue smashing stones while at least two stones
         * are available in the heap.
         *
         * Extract the two heaviest stones in each iteration.
         */
        while (pq.size() > 1) {

            first = pq.poll();
            second = pq.poll();

            /*
             * If both stones have equal weight, both are destroyed.
             * No stone needs to be inserted back into the heap.
             */
            if (first != second) {

                /*
                 * If their weights differ, the smaller stone
                 * is destroyed and the remaining weight is
                 * inserted back into the Max Heap.
                 */
                pq.offer(first - second);
            }
        }

        /*
         * Step 4:
         *
         * If exactly one stone remains, return its weight.
         * Otherwise, all stones have been destroyed, so return 0.
         */
        if (pq.size() == 1) {
            return pq.poll();
        }

        return 0;
    }
}
