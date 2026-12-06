package com.dsa.phase4.heap;

import java.util.PriorityQueue;

/**
 * LeetCode 973: K Closest Points to Origin
 * <p>
 * Problem:
 * Given an array of points where points[i] = [x, y],
 * return the K points closest to the origin (0, 0).
 * <p>
 * The Euclidean distance between two points is calculated as:
 * <p>
 * distance = sqrt(x * x + y * y)
 * <p>
 * If multiple answers are possible, return them in any order.
 * <p>
 * Approach: Max Heap of Size K
 * <p>
 * We maintain one data structure:
 * <p>
 * 1. Max Heap (PriorityQueue):
 * Stores the K closest points encountered so far.
 * <p>
 * The point with the largest distance stays at the root.
 * This represents the farthest point among our current K candidates.
 * <p>
 * Whenever a closer point arrives, we can efficiently remove
 * the farthest point and replace it with the new point.
 * <p>
 * Distance Calculation:
 * <p>
 * We calculate the squared Euclidean distance:
 * <p>
 * distance = x * x + y * y
 * <p>
 * We don't need to calculate the square root because square root
 * is a monotonically increasing function.
 * <p>
 * Therefore, comparing squared distances produces the same ordering
 * as comparing actual Euclidean distances.
 * <p>
 * Scheduling Logic:
 * <p>
 * 1. Initialize a Max Heap with capacity K.
 * 2. Iterate through every point:
 * - Calculate its squared distance from the origin.
 * <p>
 * - If the heap contains fewer than K points:
 * Insert the current point.
 * <p>
 * - If the heap already contains K points:
 * Compare the current distance with the farthest point
 * currently stored at the root.
 * <p>
 * - If the current point is closer:
 * Remove the farthest point using poll().
 * Insert the current point using offer().
 * <p>
 * - Otherwise:
 * Ignore the current point.
 * <p>
 * 3. After processing all points, the heap contains exactly
 * the K closest points.
 * <p>
 * 4. Extract all K points from the heap and store them
 * in the answer array.
 * <p>
 * Why Max Heap Instead of Min Heap?
 * <p>
 * We need to maintain the K smallest distances.
 * <p>
 * To efficiently decide whether a new point should replace
 * an existing candidate, we need quick access to the farthest
 * point among our current K candidates.
 * <p>
 * A Max Heap provides:
 * - O(1) access to the farthest point using peek().
 * - O(log K) removal using poll().
 * - O(log K) insertion using offer().
 * <p>
 * A Min Heap would give access to the closest point instead,
 * making it inefficient to identify the farthest candidate.
 * <p>
 * Integer Overflow Handling:
 * <p>
 * We use long for squared distance calculations because
 * multiplying large integer coordinates can overflow int.
 * <p>
 * Time Complexity: O(N log K)
 * <p>
 * - N = Total number of points.
 * - Each point is processed once.
 * - Heap insertion and removal take O(log K).
 * - Extracting K points takes O(K log K).
 * <p>
 * Space Complexity: O(K)
 * <p>
 * - The Max Heap stores at most K points.
 * - The answer array stores K points.
 * - Excluding the output array, auxiliary space is O(K).
 */
public class KClosestPointsToOrigin {

    public int[][] kClosest(int[][] points, int k) {

        // Max Heap: Stores the K closest points encountered so far.
        // The point with the largest squared distance stays at the root.
        PriorityQueue<pointsDistance> pq = new PriorityQueue<>(k, (a, b) -> Long.compare(b.distance, a.distance));

        int[][] answer = new int[k][2];

        // Stores the squared distance of the current point.
        long distance = 0;

        // Process every point and maintain only the K closest points.
        for (int[] point : points) {

            // Calculate squared Euclidean distance from the origin.
            for (int i : point) {
                distance += (long) i * i;
            }

            // If the heap has fewer than K points, insert directly.
            if (pq.size() < k) {
                pq.offer(new pointsDistance(distance, point[0], point[1]));
            }

            // If the heap is full, replace the farthest point
            // only when the current point is closer.
            else if (distance < pq.peek().distance) {
                pq.poll();
                pq.offer(new pointsDistance(distance, point[0], point[1]));
            }

            // Reset distance before processing the next point.
            distance = 0;
        }

        // Extract the K closest points from the heap.
        for (int i = 0; i < k; i++) {

            // Max Heap returns points in descending distance order.
            pointsDistance pointsDistance = pq.poll();

            answer[i][0] = pointsDistance.points[0];
            answer[i][1] = pointsDistance.points[1];
        }

        return answer;
    }

    /**
     * Represents a point and its squared distance from the origin.
     * <p>
     * points:
     * Stores the x and y coordinates of the point.
     * <p>
     * distance:
     * Stores the squared Euclidean distance from the origin.
     */
    static class pointsDistance {

        int[] points;
        long distance;

        public pointsDistance(long distance, int point1, int point2) {
            this.distance = distance;
            this.points = new int[]{point1, point2};
        }
    }
}
