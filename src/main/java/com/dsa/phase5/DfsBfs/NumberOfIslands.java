
package com.dsa.phase5.DfsBfs;

/**
 * LeetCode 200: Number of Islands
 * <p>
 * Problem:
 * Given an m x n grid containing '1' (land) and '0' (water),
 * return the number of islands.
 * <p>
 * An island is a group of connected land cells surrounded by water.
 * Cells are considered connected only in four directions:
 * up, down, left and right.
 * <p>
 * Approach: DFS (Depth First Search) - Connected Components
 * <p>
 * Graph Representation:
 * <p>
 * 1. Every cell containing '1' represents a vertex.
 * 2. Two land cells are connected if they are adjacent
 * horizontally or vertically.
 * 3. Each disconnected group of land cells represents
 * one connected component, i.e. one island.
 * <p>
 * We do not need to construct an explicit adjacency list because
 * the grid itself represents the graph and its possible neighbours.
 * <p>
 * Algorithm:
 * <p>
 * 1. Iterate through every cell in the grid.
 * <p>
 * 2. Whenever an unvisited land cell ('1') is encountered:
 * - Increment the island count.
 * - Start DFS from that cell.
 * <p>
 * 3. DFS explores all land cells belonging to the same connected
 * component.
 * <p>
 * 4. Mark every visited land cell as 'v' so that:
 * - It is not visited again.
 * - It does not trigger another island count.
 * - Cycles do not cause infinite recursion.
 * <p>
 * 5. Continue scanning the grid until all cells are processed.
 * <p>
 * DFS Traversal Logic:
 * <p>
 * 1. If the current cell is water ('0') or already visited ('v'),
 * terminate the current recursive call.
 * <p>
 * 2. Mark the current land cell as visited ('v').
 * <p>
 * 3. Recursively explore all four possible neighbours:
 * - Up:    (i - 1, j)
 * - Left:  (i, j - 1)
 * - Down:  (i + 1, j)
 * - Right: (i, j + 1)
 * <p>
 * 4. Boundary checks ensure that DFS does not access
 * cells outside the grid.
 * <p>
 * Important:
 * Marking a cell as visited BEFORE exploring its neighbours
 * prevents revisiting the same cell through another path.
 * <p>
 * Time Complexity: O(M * N)
 * - M = Number of rows.
 * - N = Number of columns.
 * - Every cell is processed at most once.
 * <p>
 * Space Complexity: O(M * N)
 * - No additional visited data structure is required.
 * - In the worst case, the recursive call stack can contain
 * up to M * N calls.
 * <p>
 * Note:
 * The input grid is modified in-place by replacing visited
 * land cells ('1') with 'v'.
 */
public class NumberOfIslands {

    public int numIslands(char[][] grid) {

        int count = 0;

        // Traverse every cell in the grid.
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {

                // Found an unvisited land cell.
                // This represents a new connected component.
                if (grid[i][j] == '1') {

                    count++;

                    // Explore and mark the entire island.
                    dfs(grid, i, j);
                }
            }
        }

        return count;
    }

    /**
     * Explores all land cells connected to the current cell
     * using Depth First Search.
     *
     * @param grid Input grid representing the graph.
     * @param i    Current row.
     * @param j    Current column.
     */
    public void dfs(char[][] grid, int i, int j) {

        // Base condition:
        // Stop if the current cell is water or already visited.
        if (grid[i][j] == '0' || grid[i][j] == 'v') {
            return;
        }

        // Mark the current land cell as visited.
        // This must happen before exploring neighbours
        // to prevent cycles and repeated visits.
        grid[i][j] = 'v';

        // Explore the upper neighbour.
        if (i - 1 >= 0) {
            dfs(grid, i - 1, j);
        }

        // Explore the left neighbour.
        if (j - 1 >= 0) {
            dfs(grid, i, j - 1);
        }

        // Explore the lower neighbour.
        if (i + 1 < grid.length) {
            dfs(grid, i + 1, j);
        }

        // Explore the right neighbour.
        if (j + 1 < grid[0].length) {
            dfs(grid, i, j + 1);
        }
    }
}
