package com.dsa.phase4.heap;

import java.util.*;

/**
 * LeetCode Problem 692: Top K Frequent Words
 * <p>
 * Problem Link:
 * https://leetcode.com/problems/top-k-frequent-words/
 * <p>
 * Problem Statement:
 * Given an array of strings, return the k most frequent words.
 * <p>
 * If two words have the same frequency, sort them in
 * lexicographical (alphabetical) order.
 * <p>
 * Solution Approaches:
 * 1. HashMap + TreeMap (Frequency Grouping)
 * 2. HashMap + Bounded PriorityQueue (Min Heap)
 */
public class KFrequentElements {

    /**
     * Approach 1: HashMap + TreeMap
     * <p>
     * Groups words having the same frequency using a TreeMap.
     * Frequencies are maintained in descending order.
     * <p>
     * Words having the same frequency are sorted alphabetically
     * before adding them to the result.
     *
     * @param words array containing the input words
     * @param k     number of most frequent words to return
     * @return list containing the top k frequent words
     * <p>
     * Time Complexity:
     * O(n + m log m)
     * <p>
     * Space Complexity:
     * O(m)
     * <p>
     * where:
     * n = total number of words
     * m = number of distinct words
     */
    public List<String> topKFrequent(String[] words, int k) {

        /*
         * Step 1:
         *
         * Create a HashMap to calculate the frequency
         * of each word.
         *
         * Key   -> Word
         * Value -> Frequency
         */
        Map<String, Integer> map = new HashMap<>();

        for (String word : words) {
            map.put(word, map.getOrDefault(word, 0) + 1);
        }

        /*
         * Step 2:
         *
         * Create a TreeMap to group words based on their frequency.
         *
         * Key   -> Frequency
         * Value -> List of words having that frequency
         *
         * The custom comparator maintains frequencies in descending
         * order, so the highest frequency stays at the beginning.
         */
        TreeMap<Integer, List<String>> tree =
                new TreeMap<>((a, b) -> Integer.compare(b, a));

        /*
         * Iterate through the frequency map.
         *
         * computeIfAbsent() creates a new ArrayList if the frequency
         * does not already exist in the TreeMap.
         *
         * Otherwise, the word is added to the existing frequency group.
         */
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            tree.computeIfAbsent(entry.getValue(), v -> new ArrayList<>())
                    .add(entry.getKey());
        }

        List<String> res = new ArrayList<>();
        List<String> values;

        /*
         * Step 3:
         *
         * Extract frequency groups from the TreeMap.
         *
         * pollFirstEntry() returns and removes the entry having
         * the highest frequency because the TreeMap is sorted
         * in descending order.
         */
        while (k > 0 && !tree.isEmpty()) {

            values = tree.pollFirstEntry().getValue();

            /*
             * Words having the same frequency must be sorted
             * alphabetically before adding them to the result.
             */
            Collections.sort(values);

            /*
             * Step 4:
             *
             * Add words to the result until we have collected
             * exactly k words.
             */
            for (String value : values) {
                res.add(value);
                k--;

                if (k == 0) {
                    break;
                }
            }
        }

        return res;
    }

    /**
     * Approach 2: HashMap + Bounded PriorityQueue (Min Heap)
     * <p>
     * Maintains a PriorityQueue containing only the top k words.
     * <p>
     * The least desirable word stays at the root of the heap:
     * 1. Lower frequency has lower priority.
     * 2. If frequencies are equal, lexicographically larger
     * words have lower priority.
     * <p>
     * Whenever the heap size exceeds k, poll() removes the
     * least desirable word.
     *
     * @param words array containing the input words
     * @param k     number of most frequent words to return
     * @return list containing the top k frequent words
     * <p>
     * Time Complexity:
     * O(n + m log k)
     * <p>
     * Space Complexity:
     * O(m + k)
     * <p>
     * where:
     * n = total number of words
     * m = number of distinct words
     */
    public List<String> topKFrequentUsingPriorityQueue(
            String[] words, int k) {

        /*
         * Step 1:
         *
         * Create a HashMap to calculate the frequency
         * of each word.
         *
         * Key   -> Word
         * Value -> Frequency
         */
        Map<String, Integer> map = new HashMap<>();

        for (String word : words) {
            map.put(word, map.getOrDefault(word, 0) + 1);
        }

        /*
         * Step 2:
         *
         * Create a bounded Min Heap using PriorityQueue.
         *
         * Comparator:
         *
         * 1. Frequency in ascending order.
         *    Lower frequency comes first.
         *
         * 2. Word in descending lexicographical order.
         *    Alphabetically larger words come first when
         *    frequencies are equal.
         *
         * This ensures that the least desirable word stays
         * at the root and can be removed using poll().
         */
        PriorityQueue<KeyValuePair> pq = new PriorityQueue<>(
                Comparator.comparingInt((KeyValuePair a) -> a.key)
                        .thenComparing(
                                (a, b) -> b.value.compareTo(a.value)
                        )
        );

        List<String> res = new ArrayList<>(k);

        /*
         * Step 3:
         *
         * Iterate through all distinct words in the frequency map.
         *
         * Insert each word along with its frequency into the heap.
         *
         * Maintain the heap size at a maximum of k.
         *
         * If the heap size exceeds k, remove the least desirable
         * element using poll().
         *
         * This ensures that the heap always retains the
         * k most desirable words processed so far.
         */
        for (Map.Entry<String, Integer> entry : map.entrySet()) {

            pq.offer(new KeyValuePair(
                    entry.getValue(),
                    entry.getKey()
            ));

            if (pq.size() > k) {
                pq.poll();
            }
        }

        /*
         * Step 4:
         *
         * Extract the remaining k elements from the heap.
         *
         * Since the least desirable element is at the root,
         * poll() returns elements in reverse of the required order.
         *
         * addFirst() inserts each extracted word at the beginning
         * of the result list, restoring the required ordering.
         */
        while (k > 0 && !pq.isEmpty()) {
            res.addFirst(pq.poll().value);
            k--;
        }

        return res;
    }

    /**
     * Custom class representing a word and its frequency.
     * <p>
     * key   -> Frequency of the word
     * value -> Actual word
     * <p>
     * Used by the PriorityQueue approach to compare words
     * using both frequency and alphabetical ordering.
     */
    static class KeyValuePair {

        Integer key;
        String value;

        public KeyValuePair(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }
}
