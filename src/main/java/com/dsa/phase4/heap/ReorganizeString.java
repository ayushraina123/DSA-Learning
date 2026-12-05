package com.dsa.phase4.heap;

import java.util.*;

/**
 * LeetCode 767: Reorganize String
 * <p>
 * Problem:
 * Given a string s, rearrange its characters so that no two adjacent
 * characters are the same.
 * <p>
 * Every character must appear exactly as many times as it appears
 * in the original string.
 * <p>
 * If no valid rearrangement exists, return an empty string.
 * <p>
 * Approach: Greedy (Max Heap + Cooldown Queue)
 * <p>
 * We maintain two data structures:
 * <p>
 * 1. Max Heap (PriorityQueue):
 * Stores characters that are currently available for placement.
 * The character with the highest remaining frequency stays at the root.
 * This helps us prioritize the most frequent characters and reduce
 * the possibility of leaving them without valid positions.
 * <p>
 * 2. Cooldown Queue:
 * Stores characters that have just been placed and cannot be used
 * in the next position.
 * Each character stores its nextAvail position, indicating when
 * it can be placed again.
 * <p>
 * Scheduling Logic:
 * <p>
 * 1. Count the frequency of every character.
 * 2. Insert all characters into the Max Heap.
 * 3. Process positions until both the heap and cooldown queue are empty.
 * 4. At each position:
 * - Release all characters whose cooldown has expired.
 * - Select the available character with the highest frequency.
 * - Decrease its remaining frequency.
 * - Append it to the result.
 * - If more occurrences remain, move it into the cooldown queue.
 * <p>
 * Cooldown Logic:
 * <p>
 * If a character is placed at position length, it can be placed again
 * at position length + 2.
 * <p>
 * This ensures that at least one different character appears between
 * two occurrences of the same character.
 * <p>
 * Unlike Task Scheduler, idle positions are not allowed here.
 * If no character is available at a position, the algorithm skips
 * that position without appending anything.
 * The final validation checks whether the generated string is valid.
 * <p>
 * Time Complexity: O(N log K)
 * - N = Length of the input string.
 * - K = Number of distinct characters.
 * - Each character occurrence is processed through the heap.
 * <p>
 * Space Complexity: O(K)
 * - The frequency map, Max Heap and cooldown queue store at most
 * K distinct characters.
 */
public class ReorganizeString {

    public String reorganizeString(String s) {

        // Max Heap: Stores currently available characters.
        // Characters with higher remaining frequency get higher priority.
        PriorityQueue<CharacterElement> pq =
                new PriorityQueue<>((a, b) -> b.frequency - a.frequency);

        // Cooldown Queue: Stores characters waiting for their next
        // eligible position.
        Queue<CharacterElement> q = new LinkedList<>();

        // Count the frequency of each character.
        HashMap<Character, Integer> map = new HashMap<>();

        for (char c : s.toCharArray()) {
            map.put(c, map.getOrDefault(c, 0) + 1);
        }

        // Initially, all characters are available.
        for (Map.Entry<Character, Integer> entry : map.entrySet()) {
            pq.offer(new CharacterElement(entry.getKey(), entry.getValue(), 0));
        }

        StringBuilder sb = new StringBuilder();
        int length = 0;

        // Continue until all characters have been processed.
        while (!pq.isEmpty() || !q.isEmpty()) {

            // Move to the next output position.
            length++;

            // Step 1: Release all characters whose cooldown has expired.
            // Multiple characters can become available at the same position.
            while (!q.isEmpty() && q.peek().nextAvail <= length) {
                pq.offer(q.poll());
            }

            // Step 2: Select the available character with the highest frequency.
            if (!pq.isEmpty()) {

                CharacterElement element = pq.poll();

                // One occurrence of this character has been placed.
                if (element.frequency > 0) {

                    element.frequency--;

                    // The same character can be used again after one
                    // different character has occupied an intervening position.
                    element.nextAvail = length + 2;

                    sb.append(element.element);

                    // Step 3: Put the character into cooldown only if
                    // more occurrences still need to be placed.
                    q.offer(element);
                }
            }

            // If the heap is empty, this position remains unfilled.
            // Unlike Task Scheduler, idle positions cannot appear
            // in the final answer.
        }

        String answer = new String(sb);

        // Validate that no two adjacent characters are identical.
        for (int i = 0; i < answer.length() - 1; i++) {
            if (answer.charAt(i) == answer.charAt(i + 1)) {
                return "";
            }
        }

        // If characters are missing, no valid arrangement was generated.
        if (answer.length() != s.length()) {
            return "";
        }

        return answer;
    }

    /**
     * Represents a character and its scheduling information.
     * <p>
     * element:
     * The character being rearranged.
     * <p>
     * frequency:
     * Number of remaining occurrences that need to be placed.
     * <p>
     * nextAvail:
     * Earliest output position at which this character can be used again.
     */
    static class CharacterElement {

        Character element;
        int frequency;
        int nextAvail;

        CharacterElement(Character element, int frequency, int nextAvail) {
            this.element = element;
            this.frequency = frequency;
            this.nextAvail = nextAvail;
        }
    }
}
