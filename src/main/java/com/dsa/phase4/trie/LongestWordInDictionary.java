package com.dsa.phase4.trie;

import java.util.*;

/**
 * LeetCode 720: Longest Word in Dictionary
 * <p>
 * Problem:
 * Given an array of strings words representing an English dictionary,
 * return the longest word that can be built one character at a time
 * by other words in the dictionary.
 * <p>
 * A word is valid if every prefix of the word is also present in the
 * dictionary.
 * <p>
 * If multiple answers have the same length, return the
 * lexicographically smallest one.
 * <p>
 * If no valid word exists, return an empty string.
 * <p>
 * Example:
 * Input:  ["w", "wo", "wor", "worl", "world"]
 * Output: "world"
 * <p>
 * ------------------------------------------------------------
 * APPROACH 1: SORTING + HASHSET
 * ------------------------------------------------------------
 * <p>
 * Idea:
 * 1. Sort all words lexicographically.
 * 2. Maintain a HashSet containing only valid words.
 * 3. A word is valid if:
 * - Its length is 1, or
 * - Its immediate prefix (word without the last character)
 * already exists in the HashSet.
 * 4. Add every valid word to the HashSet.
 * 5. Maintain the longest valid word as the answer.
 * <p>
 * Why does checking only the immediate prefix work?
 * <p>
 * If a word's immediate prefix is valid, then all prefixes of that
 * immediate prefix are also valid.
 * <p>
 * Therefore, we only need to verify the immediate prefix instead
 * of checking every prefix independently.
 * <p>
 * Why sort lexicographically?
 * <p>
 * Lexicographical sorting ensures that a word's immediate prefix
 * appears before the word itself.
 * <p>
 * It also ensures that among words of equal length, the
 * lexicographically smallest valid word is encountered first.
 * <p>
 * Complexity:
 * N = Number of words
 * L = Maximum word length
 * S = Total number of characters across all words
 * <p>
 * Sorting: O(N * L * log N) upper bound
 * HashSet processing: O(N * L) expected, including substring
 * creation and hashing costs
 * Auxiliary space: O(S) for the HashSet, excluding sorting space
 * <p>
 * Overall time: O(N * L * log N + N * L)
 *
 */
public class LongestWordInDictionary {

    /**
     * Finds the longest valid word using sorting and HashSet.
     *
     * @param words dictionary containing candidate words
     * @return longest valid word; lexicographically smallest
     * when multiple words have the same maximum length
     */
    public String longestWord2(String[] words) {

        // Step 1: Sort words lexicographically.
        // This ensures prefixes are processed before their extensions.
        Arrays.sort(words);

        // Stores only words whose every prefix is valid.
        Set<String> validWords = new HashSet<>();

        // Stores the longest valid word found so far.
        String answer = "";

        // Step 2: Process words in lexicographical order.
        for (String word : words) {

            /*
             * A single-character word is automatically valid.
             *
             * For longer words, check whether the immediate prefix
             * (the word without its last character) is already valid.
             *
             * Example:
             * word = "apple"
             * immediate prefix = "appl"
             */
            if (word.length() == 1 ||
                    validWords.contains(word.substring(0, word.length() - 1))) {

                // The word is valid, so remember it.
                // It can now be used to validate longer words.
                validWords.add(word);

                /*
                 * Update the answer only when we find a strictly
                 * longer word.
                 *
                 * We use '>' instead of '>=' because words are
                 * already sorted lexicographically.
                 *
                 * Therefore, the first valid word of a particular
                 * length is already the lexicographically smallest.
                 */
                if (word.length() > answer.length()) {
                    answer = word;
                }
            }
        }

        // Return the longest valid word, or "" if none exists.
        return answer;
    }

    /**
     * ------------------------------------------------------------
     * APPROACH 2: SORTING + TRIE
     * ------------------------------------------------------------
     *
     * Idea:
     * 1. Sort words by descending length.
     * 2. For words of equal length, sort lexicographically.
     * 3. Insert all words into a Trie.
     * 4. Process candidates in the sorted order.
     * 5. Traverse the Trie character by character.
     * 6. After every character, check whether the reached node
     *    represents the end of a complete word.
     * 7. If every prefix is a complete word, return the candidate.
     *
     * Why check isEndOfWord after every character?
     *
     * A Trie path existing does not necessarily mean that the
     * corresponding prefix is a complete word.
     *
     * For example:
     * Dictionary = ["a", "abc"]
     *
     * The Trie contains a path for "ab", but "ab" is not a word.
     *
     * Therefore, checking only whether a child exists is insufficient.
     *
     * Why does sorting help?
     *
     * We process the longest candidates first.
     * Among equal-length candidates, the lexicographically
     * smallest is processed first.
     *
     * Thus, the first candidate whose prefixes are all complete
     * words is the answer.
     *
     * Complexity:
     * N = Number of words
     * L = Maximum word length
     * S = Total number of characters across all words
     * K = Alphabet size (26)
     *
     * Sorting: O(N * L * log N) upper bound
     * Trie construction: O(S)
     * Candidate validation: O(N * L)
     * Trie space: O(M * K), where M is the number of Trie nodes
     *
     * Overall time: O(S + N * L * log N + N * L)
     *
     */

    /**
     * Finds the longest valid word using a Trie.
     *
     * @param words dictionary containing candidate words
     * @return longest valid word; lexicographically smallest
     * when multiple words have the same maximum length
     */
    public String longestWord(String[] words) {

        /*
         * Step 1: Sort candidates.
         *
         * Primary ordering:
         * Descending word length.
         *
         * Secondary ordering:
         * Ascending lexicographical order.
         *
         * This allows us to return the first valid candidate.
         */
        List<String> strings = Arrays.stream(words).sorted(
                Comparator.comparingInt(String::length)
                        .reversed()
                        .thenComparing(Comparator.naturalOrder())
        ).toList();

        // Step 2: Create the root node of the Trie.
        TrieNode root = new TrieNode();

        // Points to the node currently being traversed.
        TrieNode currentNode = root;

        /*
         * Step 3: Insert every word into the Trie.
         *
         * For every character:
         * - Calculate its array index.
         * - Create a child node if it does not exist.
         * - Move to that child.
         *
         * After processing the complete word, mark its final
         * node as an end-of-word node.
         */
        for (String string : strings) {

            for (char c : string.toCharArray()) {

                // Convert lowercase character into an array index.
                int index = c - 'a';

                // Create a node only if this character path is missing.
                if (currentNode.children[index] == null) {
                    currentNode.children[index] = new TrieNode();
                }

                // Move to the next Trie node.
                currentNode = currentNode.children[index];
            }

            // Mark the final node as a complete word.
            currentNode.isEndOfWord = true;

            // Reset to root before inserting the next word.
            currentNode = root;
        }

        /*
         * Step 4: Find the longest valid candidate.
         *
         * Candidates are already sorted by:
         * 1. Descending length.
         * 2. Ascending lexicographical order.
         *
         * Therefore, the first valid candidate is the answer.
         */
        for (String string : strings) {

            // Every candidate must be checked from the Trie root.
            currentNode = root;

            // Assume the candidate is valid until a prefix fails.
            boolean isFound = true;

            // Traverse the candidate character by character.
            for (char c : string.toCharArray()) {

                int index = c - 'a';

                // If the required character path does not exist,
                // this candidate cannot be valid.
                if (currentNode.children[index] == null) {
                    isFound = false;
                    break;
                }

                // Move to the node representing the current prefix.
                currentNode = currentNode.children[index];

                /*
                 * The current prefix must itself be a complete word.
                 *
                 * If it is not, none of the longer prefixes of this
                 * candidate can make the candidate valid.
                 */
                if (!currentNode.isEndOfWord) {
                    isFound = false;
                    break;
                }
            }

            // All prefixes are complete words.
            // Since candidates are sorted, this is the answer.
            if (isFound) {
                return string;
            }
        }

        // No valid candidate was found.
        return "";
    }
}
