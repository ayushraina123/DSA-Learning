package com.dsa.phase4.trie;

/**
 * LeetCode Problem 211: Design Add and Search Words Data Structure
 *
 * <p>
 * Problem Link:
 * https://leetcode.com/problems/design-add-and-search-words-data-structure/
 * </p>
 *
 * <p>
 * Problem Statement:
 * Design a data structure that supports adding words and searching words.
 * </p>
 *
 * <p>
 * The search operation supports a wildcard character '.' which can
 * match any single character.
 * </p>
 *
 * <p>
 * Solution Approach:
 * Trie + DFS + Backtracking
 * </p>
 */
public class DesignAddAndSearchWordsDataStructure {
}

class WordDictionary {

    TrieNode root;

    public WordDictionary() {
        root = new TrieNode();
    }

    /**
     * Adds a word to the Trie.
     *
     * <p>
     * Traverses the word character by character and creates new
     * TrieNodes whenever the corresponding child does not exist.
     * </p>
     *
     * <p>
     * Existing nodes are reused to maintain common prefixes
     * between different words.
     * </p>
     *
     * @param word word to be inserted into the Trie
     *
     *             <p>
     *             Time Complexity: O(L)
     *             </p>
     *
     *             <p>
     *             Space Complexity: O(L) worst case for newly created nodes.
     *             </p>
     *
     *             <p>
     *             L = length of the input word
     *             </p>
     */
    public void addWord(String word) {

        TrieNode current = root;

        /*
         * Step 1:
         *
         * Traverse the word character by character.
         *
         * Convert each character into its corresponding
         * array index using c - 'a'.
         */
        for (Character c : word.toCharArray()) {

            int index = c - 'a';

            /*
             * Step 2:
             *
             * Check whether the corresponding child node exists.
             *
             * If it does not exist, create a new TrieNode.
             *
             * If it already exists, reuse the existing node.
             *
             * This allows words having common prefixes to
             * share the same Trie nodes.
             */
            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }

            /*
             * Step 3:
             *
             * Move to the corresponding child node.
             */
            current = current.children[index];
        }

        /*
         * Step 4:
         *
         * Mark the last node as the end of a complete word.
         *
         * This is important because a Trie path can represent
         * both a complete word and a prefix of another word.
         */
        current.isEndOfWord = true;
    }

    /**
     * Searches for a word in the Trie.
     *
     * <p>
     * Delegates the search operation to a recursive helper method
     * because wildcard characters can introduce multiple
     * possible paths.
     * </p>
     *
     * @param word word to search, potentially containing '.'
     * @return true if a complete matching word exists, otherwise false
     *
     * <p>
     * Time Complexity:
     * O(L) without wildcards.
     * O(min(K^L, N)) worst case.
     * </p>
     *
     * <p>
     * Space Complexity: O(L) for the recursive call stack.
     * </p>
     *
     * <p>
     * L = length of search word
     * K = alphabet size (26)
     * N = number of nodes in the Trie
     * </p>
     */
    public boolean search(String word) {

        /*
         * Start searching from the root node.
         *
         * Index 0 represents the first character of the search word.
         *
         * The recursive helper handles both normal characters
         * and wildcard characters.
         */
        return searchWord(root, word, 0);
    }

    /**
     * Recursive helper method to search for a word in the Trie.
     *
     * <p>
     * Handles two types of characters:
     * <p>
     * 1. Normal characters: Follow exactly one corresponding child.
     * 2. Wildcard '.': Explore all available children using DFS.
     * </p>
     *
     * <p>
     * Backtracking is used when a wildcard introduces multiple
     * possible paths. If one path fails, the algorithm returns
     * to the previous node and explores another available path.
     * </p>
     *
     * @param node  current TrieNode
     * @param word  word being searched
     * @param index current character position in the search word
     * @return true if any path forms a complete matching word
     */
    private boolean searchWord(TrieNode node, String word, int index) {

        /*
         * Step 1: Base Condition
         *
         * If we have processed every character in the search word,
         * check whether the current TrieNode represents the end
         * of a complete word.
         *
         * Reaching the end of a Trie path is not sufficient.
         * We must verify isEndOfWord because the path might
         * represent only a prefix of another word.
         */
        if (index == word.length()) {
            return node.isEndOfWord;
        }

        /*
         * Step 2:
         *
         * Get the current character that needs to be matched.
         */
        char c = word.charAt(index);

        /*
         * Step 3: Normal Character
         *
         * If the current character is not '.',
         * we have exactly one possible path to follow.
         *
         * Calculate its corresponding child index.
         *
         * If the child does not exist, the word cannot match.
         *
         * Otherwise, recursively process the next character
         * by moving to the corresponding child node.
         */
        if (c != '.') {

            int childIndex = c - 'a';

            /*
             * No corresponding child exists.
             * Therefore, the search path is invalid.
             */
            if (node.children[childIndex] == null) {
                return false;
            }

            /*
             * Move to the matching child and recursively
             * search the remaining characters.
             *
             * index + 1 indicates that the current character
             * has already been successfully processed.
             */
            return searchWord(
                    node.children[childIndex],
                    word,
                    index + 1
            );
        }

        /*
         * Step 4: Wildcard Character ('.')
         *
         * A wildcard can match any single character.
         *
         * Unlike a normal character, we cannot follow just
         * one child because multiple paths are possible.
         *
         * Therefore, iterate through all available children
         * and recursively explore each possible path.
         *
         * This is DFS with backtracking.
         */
        for (TrieNode child : node.children) {

            /*
             * Ignore null children because they do not
             * represent valid paths in the Trie.
             */
            if (child != null) {

                /*
                 * Recursively explore this possible path.
                 *
                 * If any recursive call returns true,
                 * we have found a valid matching word.
                 *
                 * Return immediately because only one
                 * successful path is required.
                 */
                if (searchWord(child, word, index + 1)) {
                    return true;
                }
            }
        }

        /*
         * Step 5: Backtracking / Failure
         *
         * If execution reaches here, every available child
         * has been explored and none produced a valid match.
         *
         * Return false so the previous recursive call can
         * continue exploring its remaining possible paths.
         */
        return false;
    }
}
