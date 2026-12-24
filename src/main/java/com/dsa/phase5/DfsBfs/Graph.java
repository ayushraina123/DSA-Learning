package com.dsa.phase5.DfsBfs;

import java.util.*;

public class Graph {
    private Map<String, List<String>> adjacencyList = new HashMap<>();

    public boolean addVertex(String vertex) {
        if (adjacencyList.containsKey(vertex)) {
            return false;
        }
        adjacencyList.put(vertex, new ArrayList<>());
        return true;
    }

    public boolean addEdge(String vertex1, String vertex2) {
        if (adjacencyList.containsKey(vertex1) && adjacencyList.containsKey(vertex2)) {
            adjacencyList.get(vertex1).add(vertex2);
            adjacencyList.get(vertex2).add(vertex1);
            return true;
        }
        return false;
    }

    public boolean removeEdge(String vertex1, String vertex2) {
        if (adjacencyList.containsKey(vertex1) && adjacencyList.containsKey(vertex2)) {
            adjacencyList.get(vertex1).remove(vertex2);
            adjacencyList.get(vertex2).remove(vertex1);
            return true;
        }
        return false;
    }

    public boolean removeVertex(String vertex) {
        if (adjacencyList.containsKey(vertex)) {
            for (String otherVertex : adjacencyList.get(vertex)) {
                adjacencyList.get(otherVertex).remove(vertex);
            }
            adjacencyList.remove(vertex);
            return true;
        }
        return false;
    }

    public void printGraph() {
        for (Map.Entry<String, List<String>> graph : adjacencyList.entrySet()) {
            System.out.print(graph.getKey() + " : ");

            for (String s : graph.getValue()) {
                System.out.print(s + " , ");
            }
            System.out.println();
        }
    }

    public List<String> bfs(String start) {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String node = queue.poll();
            result.add(node);

            for (String neighbor : adjacencyList.get(node)) {
                if (!visited.contains(neighbor)) {
                    queue.add(neighbor);
                    visited.add(neighbor);
                }
            }
        }
        return result;
    }

    public List<String> dfs(String start) {
        Set<String> visited = new HashSet<>();
        return dfsHelper(new ArrayList<>(), start, visited);
    }

    private List<String> dfsHelper(List<String> result, String node, Set<String> visited) {
        if (visited.contains(node)) {
            return result;
        }

        visited.add(node);
        result.add(node);
        for (String s : adjacencyList.get(node)) {
            dfsHelper(result, s, visited);
        }

        return result;
    }
}
