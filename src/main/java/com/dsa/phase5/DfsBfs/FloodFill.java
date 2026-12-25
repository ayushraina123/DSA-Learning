package com.dsa.phase5.DfsBfs;

/**
 * LeetCode 733: Flood Fill
 * <p>
 * Problem:
 * Given an image represented by an m x n integer grid, along with
 * a starting pixel (sr, sc) and a target color, perform a flood fill.
 * <p>
 * Flood fill changes the color of the starting pixel and all
 * four-directionally connected pixels having the same original color.
 * <p>
 * Cells are considered connected only in four directions:
 * up, down, left and right.
 * <p>
 * Approach: DFS (Depth First Search) - Connected Region Traversal
 * <p>
 * Graph Representation:
 * <p>
 * 1. Every pixel in the image represents a vertex.
 * 2. Two pixels are connected if they are adjacent horizontally
 * or vertically.
 * 3. Only pixels having the same original color as the starting
 * pixel belong to the region that needs to be filled.
 * <p>
 * We do not need to construct an explicit adjacency list because
 * the image itself represents the graph and its possible neighbours.
 * <p>
 * Algorithm:
 * <p>
 * 1. Identify the original color of the starting pixel.
 * <p>
 * 2. Start DFS from the given starting coordinates (sr, sc).
 * <p>
 * 3. For every pixel visited by DFS:
 * - Check whether its color matches the original color.
 * - If it does not match, terminate the current recursive call.
 * - If it already has the target color, terminate the call.
 * - Otherwise, replace its color with the target color.
 * <p>
 * 4. Recursively explore all four possible neighbours:
 * - Up
 * - Down
 * - Right
 * - Left
 * <p>
 * 5. Continue until all connected pixels having the original
 * color have been processed.
 * <p>
 * DFS Traversal Logic:
 * <p>
 * 1. If the current pixel does not have the original color,
 * terminate the current recursive call.
 * <p>
 * 2. If the current pixel already has the target color,
 * terminate the current recursive call.
 * <p>
 * 3. Change the current pixel's color to the target color.
 * This also marks the pixel as visited.
 * <p>
 * 4. Recursively explore all four possible neighbours.
 * <p>
 * 5. Boundary checks ensure DFS does not access pixels
 * outside the image.
 * <p>
 * Important:
 * <p>
 * 1. The original color must be stored before starting DFS
 * because the image is modified during traversal.
 * <p>
 * 2. The target color check is important when the original
 * color and target color are identical.
 * <p>
 * Without this check, DFS could repeatedly visit the same
 * pixels because changing their color would not mark them
 * as visited.
 * <p>
 * 3. Marking a pixel by changing its color BEFORE exploring
 * its neighbours prevents revisiting the same pixel through
 * another recursive path.
 * <p>
 * 4. No separate visited matrix is required because the
 * modified image itself keeps track of visited pixels.
 * <p>
 * Time Complexity: O(M * N)
 * - M = Number of rows.
 * - N = Number of columns.
 * - Every reachable pixel is processed at most once.
 * <p>
 * Space Complexity: O(M * N)
 * - No additional visited data structure is required.
 * - In the worst case, the recursive call stack can contain
 * up to M * N calls.
 * <p>
 * Note:
 * The input image is modified in-place by replacing all
 * eligible pixels with the target color.
 */
public class FloodFill {

    public int[][] floodFill(int[][] image, int sr, int sc, int color) {

        // Store the original color before modifying the image.
        int original = image[sr][sc];

        // Start DFS from the given starting pixel.
        return dfs(image, sr, sc, color, original);
    }

    /**
     * Explores all pixels connected to the current pixel
     * that have the same original color using DFS.
     *
     * @param image    Input image representing the graph.
     * @param sr       Current row.
     * @param sc       Current column.
     * @param color    Target color to apply.
     * @param original Original color of the starting pixel.
     * @return Modified image after flood fill.
     */
    public int[][] dfs(int[][] image, int sr, int sc,
                       int color, int original) {

        // Base conditions:
        // Stop if the current pixel does not belong to the
        // original color region.
        //
        // Also stop if the pixel already has the target color.
        if (image[sr][sc] != original || image[sr][sc] == color) {
            return image;
        }

        // Change the current pixel's color.
        // This also marks the pixel as visited.
        image[sr][sc] = color;

        // Explore the upper neighbour.
        if (sr - 1 >= 0) {
            dfs(image, sr - 1, sc, color, original);
        }

        // Explore the lower neighbour.
        if (sr + 1 < image.length) {
            dfs(image, sr + 1, sc, color, original);
        }

        // Explore the right neighbour.
        if (sc + 1 < image[0].length) {
            dfs(image, sr, sc + 1, color, original);
        }

        // Explore the left neighbour.
        if (sc - 1 >= 0) {
            dfs(image, sr, sc - 1, color, original);
        }

        return image;
    }
}
