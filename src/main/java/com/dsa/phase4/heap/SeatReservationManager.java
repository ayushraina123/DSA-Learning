package com.dsa.phase4.heap;

import java.util.PriorityQueue;

/**
 * LeetCode 1845: Seat Reservation Manager
 * <p>
 * Problem:
 * Initially, there are n seats numbered from 1 to n.
 * <p>
 * Implement a SeatManager that supports two operations:
 * <p>
 * 1. reserve():
 * Reserve and return the smallest available seat number.
 * <p>
 * 2. unreserve(seatNumber):
 * Make a previously reserved seat available again.
 * <p>
 * Approach: Greedy (Min Heap / PriorityQueue)
 * <p>
 * We maintain one data structure:
 * <p>
 * 1. Min Heap (PriorityQueue):
 * Stores all currently available seat numbers.
 * The smallest available seat always stays at the root.
 * <p>
 * This allows us to efficiently retrieve and reserve
 * the smallest available seat.
 * <p>
 * Scheduling Logic:
 * <p>
 * 1. Initially, insert all seat numbers from 1 to n into the Min Heap.
 * 2. When reserve() is called:
 * - Remove and return the smallest available seat using poll().
 * 3. When unreserve(seatNumber) is called:
 * - Insert the seat number back into the Min Heap using offer().
 * <p>
 * Why No Duplicate Check Is Required:
 * <p>
 * The problem guarantees that unreserve() is called only for
 * a previously reserved seat.
 * <p>
 * Therefore, the seat being inserted is not already present
 * in the Min Heap.
 * <p>
 * We don't need an additional HashSet to track reserved seats.
 * <p>
 * Time Complexity:
 * <p>
 * Constructor: O(n log n)
 * - Insert n seats individually into the PriorityQueue.
 * <p>
 * reserve(): O(log n)
 * - poll() removes the minimum element and restores the heap.
 * <p>
 * unreserve(): O(log n)
 * - offer() inserts an element and restores the heap.
 * <p>
 * Space Complexity: O(n)
 * - The PriorityQueue stores at most n available seats.
 */
public class SeatReservationManager {
}

/**
 * Manages seat reservations using a Min Heap.
 * <p>
 * The PriorityQueue always maintains the smallest
 * available seat at its root.
 */
class SeatManager {

    // Min Heap: Stores currently available seat numbers.
    PriorityQueue<Integer> pq;

    public SeatManager(int n) {

        // Initialize the Min Heap with the given capacity.
        pq = new PriorityQueue<>(n);

        // Initially, all seats are available.
        for (int i = 1; i < n + 1; i++) {
            pq.offer(i);
        }
    }

    /**
     * Reserves and returns the smallest available seat.
     * <p>
     * poll() retrieves and removes the root element,
     * ensuring that the smallest available seat is reserved.
     */
    public int reserve() {
        return pq.poll();
    }

    /**
     * Makes a previously reserved seat available again.
     * <p>
     * Since the problem guarantees that the seat was
     * previously reserved, it cannot already exist in the heap.
     * <p>
     * Therefore, no duplicate check is required.
     */
    public void unreserve(int seatNumber) {
        pq.offer(seatNumber);
    }
}
