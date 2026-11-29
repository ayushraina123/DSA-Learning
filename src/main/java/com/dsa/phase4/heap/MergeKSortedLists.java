package com.dsa.phase4.heap;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * LeetCode 23: Merge K Sorted Lists
 * <p>
 * Problem:
 * You are given an array of K linked lists, where each linked list
 * is sorted in ascending order.
 * <p>
 * Merge all the linked lists into one sorted linked list
 * and return its head.
 * <p>
 * ------------------------------------------------------------
 * Approach 1: Min Heap (PriorityQueue<Integer>)
 * ------------------------------------------------------------
 * <p>
 * We use a Min Heap to store all the elements from the K linked lists.
 * <p>
 * Since a Min Heap always keeps the smallest element at its root,
 * we can repeatedly extract the smallest element to construct
 * the final sorted linked list.
 * <p>
 * Steps:
 * 1. Traverse all K linked lists and insert every node's value
 * into the Min Heap.
 * 2. If the heap is empty, return null.
 * 3. Extract the smallest element from the heap and create
 * the head of the resulting linked list.
 * 4. Continue extracting elements from the heap and attach
 * them to the resulting linked list.
 * 5. Return the head of the merged linked list.
 * <p>
 * Time Complexity: O(N log N)
 * - N is the total number of nodes across all K linked lists.
 * - Inserting N elements into the heap takes O(N log N).
 * - Extracting N elements from the heap takes O(N log N).
 * <p>
 * Space Complexity: O(N)
 * - The Min Heap stores all N elements.
 * - A new linked list containing N nodes is created.
 * <p>
 * ------------------------------------------------------------
 * Approach 2: Optimized Min Heap (PriorityQueue<ListNode>)
 * ------------------------------------------------------------
 * <p>
 * Instead of inserting all N elements into the heap,
 * we maintain only the current head node of each non-empty list.
 * <p>
 * Since every individual linked list is already sorted,
 * the next node in a list cannot be smaller than its current node.
 * Therefore, the smallest element among the current K heads
 * is guaranteed to be the smallest element across all remaining nodes.
 * <p>
 * Steps:
 * 1. Insert the head node of every non-empty linked list into the heap.
 * 2. Extract the smallest node from the heap.
 * 3. Attach the extracted node to the resulting linked list.
 * 4. Check whether the extracted node has a next node.
 * If it does, insert that next node into the heap.
 * 5. Repeat until the heap becomes empty.
 * 6. Return the head of the merged linked list.
 * <p>
 * Time Complexity: O(N log K)
 * - N is the total number of nodes.
 * - At most K nodes are present in the heap at any time.
 * - Every node is inserted and removed from the heap once.
 * <p>
 * Space Complexity: O(K)
 * - The heap stores at most K nodes.
 * - The original linked list nodes are reused.
 */
public class MergeKSortedLists {

    /**
     * Approach 1: Min Heap using Integer values.
     * <p>
     * Stores all values from the K linked lists in the heap
     * and constructs a completely new sorted linked list.
     * <p>
     * Time Complexity: O(N log N)
     * Space Complexity: O(N)
     */
    public ListNode mergeKLists(ListNode[] lists) {

        // Min Heap: Stores all values from the K linked lists.
        // The smallest element always stays at the root.
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        // Step 1: Traverse all K linked lists.
        // Insert every node's value into the Min Heap.
        for (ListNode node : lists) {

            ListNode temp = node;

            while (temp != null) {
                minHeap.add(temp.val);
                temp = temp.next;
            }
        }

        // If all linked lists are empty, return null.
        if (minHeap.isEmpty()) {
            return null;
        }

        // Step 2: Extract the smallest element from the heap.
        // Use it to create the head of the resulting linked list.
        ListNode listNode = new ListNode(minHeap.poll());

        // Maintain a pointer to the last node of the resulting list.
        ListNode cur = listNode;

        // Step 3: Continue extracting the smallest elements
        // and attach them to the resulting linked list.
        while (!minHeap.isEmpty()) {

            cur.next = new ListNode(minHeap.poll());

            // Move the pointer to the newly created node.
            cur = cur.next;
        }

        // Return the head of the merged sorted linked list.
        return listNode;
    }

    /**
     * Approach 2: Optimized Min Heap using ListNode.
     * <p>
     * Instead of inserting all elements into the heap,
     * we insert only the head node of each non-empty linked list.
     * <p>
     * Whenever we extract a node, we insert its next node
     * into the heap, if one exists.
     * <p>
     * This ensures that the heap maintains at most K nodes
     * at any point in time.
     * <p>
     * Time Complexity: O(N log K)
     * Space Complexity: O(K)
     */
    public ListNode mergeKLists2(ListNode[] lists) {

        // Min Heap: Stores the current available node
        // from each linked list.
        // Comparator compares nodes using their values.
        PriorityQueue<ListNode> minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a.val));

        // Step 1: Insert the head node of every non-empty linked list.
        for (ListNode node : lists) {
            if (node != null) {
                minHeap.add(node);
            }
        }

        // If all linked lists are empty, return null.
        if (minHeap.isEmpty()) {
            return null;
        }

        // Head of the resulting merged linked list.
        ListNode head = null;

        // Pointer to the last node of the resulting linked list.
        ListNode cur = null;

        // Step 2: Extract the smallest node until the heap is empty.
        while (!minHeap.isEmpty()) {

            // Extract the node with the smallest value.
            ListNode smallest = minHeap.poll();

            // Step 3: Initialize the head of the resulting list
            // when the first node is extracted.
            if (head == null) {
                head = smallest;
                cur = head;
            } else {
                // Attach the extracted node to the resulting list.
                cur.next = smallest;
                cur = cur.next;
            }

            // Step 4: Insert the next node from the same linked list,
            // if one exists.
            if (smallest.next != null) {
                minHeap.add(smallest.next);
            }
        }

        // Return the head of the merged sorted linked list.
        return head;
    }
}

class ListNode {

    int val;
    ListNode next;

    ListNode() {
    }

    ListNode(int val) {
        this.val = val;
    }

    ListNode(int val, ListNode next) {
        this.val = val;
        this.next = next;
    }
}
