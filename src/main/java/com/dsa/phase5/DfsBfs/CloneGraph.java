package com.dsa.phase5.DfsBfs;

import java.util.*;

/**
 * LeetCode 133: Clone Graph
 * <p>
 * Problem:
 * Given a reference to a node in a connected undirected graph,
 * return a deep copy (clone) of the graph.
 * <p>
 * Each node contains:
 * - An integer value.
 * - A list of references to its neighbouring nodes.
 * <p>
 * The cloned graph must contain entirely new Node objects while
 * preserving the original graph's structure and connections.
 * <p>
 * Approach: BFS (Breadth First Search) - Graph Cloning
 * <p>
 * Graph Representation:
 * <p>
 * 1. Every Node object represents a vertex.
 * 2. Each node maintains references to its neighbouring nodes
 * through an adjacency list.
 * 3. Since the graph is undirected, an edge between two nodes
 * represents a connection in both directions.
 * <p>
 * We do not need to construct an explicit adjacency list because
 * the Node objects already maintain their neighbours.
 * <p>
 * Data Structures:
 * <p>
 * 1. Queue<Node>:
 * - Stores original graph nodes waiting to be processed.
 * - Used to perform BFS traversal.
 * <p>
 * 2. Map<Node, Node>:
 * - Maps every original node to its corresponding cloned node.
 * - Prevents creating duplicate clones.
 * - Also acts as the visited structure.
 * <p>
 * Algorithm:
 * <p>
 * 1. If the input node is null, return null.
 * <p>
 * 2. Create a clone of the starting node.
 * <p>
 * 3. Initialize a HashMap and store the mapping between
 * the original starting node and its clone.
 * <p>
 * 4. Add the original starting node to the BFS queue.
 * <p>
 * 5. While the queue is not empty:
 * - Remove an original node from the queue.
 * - Retrieve its corresponding cloned node from the map.
 * - Iterate through all neighbours of the original node.
 * <p>
 * 6. For every neighbour:
 * - Check whether it already exists in the map.
 * - If it does not exist:
 * - Create a clone of the neighbour.
 * - Store the original-to-clone mapping.
 * - Add the original neighbour to the queue.
 * - Add the neighbour's clone to the current cloned node's
 * neighbour list.
 * <p>
 * 7. Return the cloned starting node.
 * <p>
 * BFS Traversal Logic:
 * <p>
 * 1. Remove an original node from the queue.
 * <p>
 * 2. Retrieve its corresponding cloned node using the HashMap.
 * <p>
 * 3. Iterate through all neighbours of the original node.
 * <p>
 * 4. If a neighbour does not exist in the map:
 * - Create its clone.
 * - Store the mapping.
 * - Add the original neighbour to the queue.
 * <p>
 * 5. Add the cloned neighbour to the current cloned node's
 * neighbour list.
 * <p>
 * 6. Continue until all reachable nodes have been processed.
 * <p>
 * Important:
 * <p>
 * 1. The HashMap serves two purposes:
 * - Maintains the mapping between original and cloned nodes.
 * - Keeps track of which original nodes have already been visited.
 * <p>
 * Therefore, a separate visited HashSet is not required.
 * <p>
 * 2. A clone must be created and inserted into the map BEFORE
 * adding the original neighbour to the queue.
 * <p>
 * This ensures that every node waiting in the queue already
 * has a corresponding clone in the map.
 * <p>
 * 3. Cycles are handled naturally.
 * <p>
 * When BFS encounters an already visited node, its existing
 * clone is reused instead of creating another clone.
 * <p>
 * 4. Shared neighbours are also handled correctly.
 * <p>
 * Every original node has exactly one corresponding cloned node,
 * regardless of how many other nodes reference it.
 * <p>
 * 5. The following statement reconstructs the graph's edges:
 * <p>
 * current.neighbors.add(map.get(neighbor));
 * <p>
 * It adds the cloned neighbour to the current cloned node's
 * neighbour list, preserving the original graph's connections.
 * <p>
 * 6. Using Node as the HashMap key represents the relationship
 * between the original node object and its cloned object.
 * <p>
 * Time Complexity: O(V + E)
 * - V = Number of vertices (nodes).
 * - E = Number of edges.
 * - Every vertex is processed exactly once.
 * - Every edge is examined during neighbour traversal.
 * <p>
 * Space Complexity: O(V)
 * - HashMap stores one mapping per original node.
 * - BFS queue stores original nodes waiting to be processed.
 * - In the worst case, both require O(V) space.
 * <p>
 * Note:
 * The original graph remains unchanged.
 * The returned graph contains entirely new Node objects.
 */
public class CloneGraph {

    public Node cloneGraph(Node node) {

        // Handle the edge case where the input graph is empty.
        if (node == null) return null;

        // Create a clone of the starting node.
        Node head = new Node(node.val);

        // Maps original nodes to their corresponding cloned nodes.
        Map<Node, Node> map = new HashMap<>();

        // Queue stores original nodes for BFS traversal.
        Queue<Node> queue = new LinkedList<>();

        // Add the starting node to the queue.
        queue.add(node);

        // Store the mapping between the original node and its clone.
        map.put(node, head);

        Node current;

        // Continue BFS until all reachable nodes are processed.
        while (!queue.isEmpty()) {

            // Retrieve the next original node.
            Node cur = queue.poll();

            // Retrieve its corresponding cloned node.
            current = map.get(cur);

            // Explore all neighbours of the current original node.
            for (Node neighbor : cur.neighbors) {

                // Check whether the neighbour has already been cloned.
                if (!map.containsKey(neighbor)) {

                    // Create a clone of the neighbour.
                    Node newNode = new Node(neighbor.val);

                    // Store the original-to-clone mapping.
                    map.put(neighbor, newNode);

                    // Add the original neighbour to the BFS queue.
                    queue.add(neighbor);
                }

                // Establish the edge between the cloned nodes.
                // Reuse the existing clone if the neighbour was
                // already visited.
                current.neighbors.add(map.get(neighbor));
            }
        }

        // Return the cloned starting node.
        return head;
    }
}

/**
 * Node representation of the graph.
 * <p>
 * Each node contains an integer value and a list of references
 * to its neighbouring nodes.
 */
class Node {

    public int val;
    public List<Node> neighbors;

    public Node() {
        val = 0;
        neighbors = new ArrayList<>();
    }

    public Node(int _val) {
        val = _val;
        neighbors = new ArrayList<>();
    }

    public Node(int _val, ArrayList<Node> _neighbors) {
        val = _val;
        neighbors = _neighbors;
    }
}