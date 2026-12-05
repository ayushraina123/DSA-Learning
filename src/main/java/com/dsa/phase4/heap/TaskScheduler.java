package com.dsa.phase4.heap;

import java.util.*;

/**
 * LeetCode 621: Task Scheduler
 * <p>
 * Problem:
 * Given a list of CPU tasks represented by characters and a cooldown
 * period n, schedule the tasks such that the same task must have at
 * least n intervals between two executions.
 * <p>
 * Each interval can execute one task or remain idle.
 * <p>
 * Return the minimum number of intervals required to complete all tasks.
 * <p>
 * Approach: Greedy (Max Heap + Cooldown Queue)
 * <p>
 * We maintain two data structures:
 * <p>
 * 1. PriorityQueue (Max Heap):
 * Stores tasks that are currently available for execution.
 * The task with the highest remaining frequency stays at the root.
 * This helps us execute the most frequent task first and avoid
 * unnecessary idle intervals.
 * <p>
 * 2. Cooldown Queue:
 * Stores tasks that have been executed but cannot be executed again
 * until their cooldown period expires.
 * Each task stores its nextAvailable time.
 * <p>
 * Scheduling Logic:
 * <p>
 * 1. Count the frequency of each task.
 * 2. Insert all tasks into the Max Heap.
 * 3. Process intervals until both the heap and cooldown queue are empty.
 * 4. At each interval:
 * - Move all tasks whose cooldown has expired back into the Max Heap.
 * - Execute the task with the highest remaining frequency.
 * - Decrease its frequency.
 * - If it still has remaining executions, put it into the cooldown queue.
 * - If no task is available, the CPU remains idle for that interval.
 * <p>
 * nextAvailable = currentTime + n + 1
 * <p>
 * The +1 accounts for the interval in which the task was executed.
 * <p>
 * Time Complexity: O(T log K)
 * - T = Total intervals, including idle intervals.
 * - K = Number of distinct tasks.
 * <p>
 * Space Complexity: O(K)
 * - The heap, cooldown queue and frequency map store at most K tasks.
 */
public class TaskScheduler {

    public int leastInterval(char[] tasks, int n) {

        // Max Heap: Stores currently available tasks.
        // Tasks with higher remaining frequency get higher priority.
        PriorityQueue<Task> pq =
                new PriorityQueue<>((a, b) -> b.frequency - a.frequency);

        // Cooldown Queue: Stores tasks waiting for their cooldown to expire.
        Queue<Task> q = new LinkedList<>();

        // Count the frequency of each task.
        Map<Character, Integer> map = new HashMap<>();

        for (char c : tasks) {
            map.put(c, map.getOrDefault(c, 0) + 1);
        }

        // Initially, all tasks are available for execution.
        for (Map.Entry<Character, Integer> entry : map.entrySet()) {
            pq.offer(new Task(entry.getKey(), entry.getValue(), 0));
        }

        int time = 0;

        // Continue until every task has been executed.
        while (!pq.isEmpty() || !q.isEmpty()) {

            // Move to the next CPU interval.
            time++;

            // Step 1: Release tasks whose cooldown has expired.
            // Since the queue is ordered by nextAvailable time,
            // we only need to check its front.
            while (!q.isEmpty() && q.peek().nextAvailable <= time) {
                pq.offer(q.poll());
            }

            // Step 2: Execute the available task with the highest frequency.
            if (!pq.isEmpty()) {

                Task current = pq.poll();

                // One execution of this task is now complete.
                current.frequency--;

                // Step 3: If more executions are required,
                // move the task into the cooldown queue.
                if (current.frequency > 0) {

                    // The task can execute again only after n intervals.
                    current.nextAvailable = time + n + 1;

                    q.offer(current);
                }
            }

            // If the heap is empty but the cooldown queue is not,
            // this interval is idle. Time still advances.
        }

        // Total intervals required, including idle intervals.
        return time;
    }

    /**
     * Represents a task and its scheduling information.
     * <p>
     * task:
     * The character representing the task.
     * <p>
     * frequency:
     * Number of remaining executions.
     * <p>
     * nextAvailable:
     * Earliest interval at which the task can execute again.
     */
    static class Task {

        Character task;
        int frequency;
        int nextAvailable;

        Task(Character task, int frequency, int nextAvailable) {
            this.task = task;
            this.frequency = frequency;
            this.nextAvailable = nextAvailable;
        }
    }
}
