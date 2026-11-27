# Heap Fundamentals to Advanced Java PriorityQueue

A step-by-step study guide based on our heap-learning sessions.

> This is a reconstructed learning guide, not a verbatim transcript of
> every earlier chat message. It keeps the same learning progression,
> uses simple explanations, and includes the Java implementation and
> examples we discussed.

------------------------------------------------------------------------

# Step 1 --- Understanding Heap

## 1.1 What is a Heap?

A **Heap** is a special type of binary tree that follows two rules:

1.  It must be a **Complete Binary Tree**.
2.  It must follow a **Heap Property**.

Let's understand both.

### Complete Binary Tree

A binary tree is complete when:

-   Every level is completely filled, except possibly the last level.
-   The last level is filled from **left to right**.

For example, this is a complete binary tree:

``` text
          50
        /    \
      30      40
     /  \    /
   10   20  35
```

This is not complete:

``` text
          50
        /    \
      30      40
        \    /
        20  35
```

There is a gap on the left side of the last level. A complete binary
tree cannot have that gap.

### Heap Property

There are two common types of heaps:

**Max Heap**

-   Every parent must be greater than or equal to its children.
-   The largest value is always at the root.

``` text
          50
        /    \
      30      40
     /  \    /
   10   20  35
```

**Min Heap**

-   Every parent must be less than or equal to its children.
-   The smallest value is always at the root.

``` text
          10
        /    \
      20      15
     /  \    /
   40   30  35
```

Remember:

-   Max Heap: maximum element at the root.
-   Min Heap: minimum element at the root.

A heap is **not necessarily a sorted tree**. It only guarantees the
relationship between each parent and its children. For example, in a Max
Heap, the left child does not have to be greater than the right child.

## 1.2 Why do we use a Heap?

A heap is useful when we repeatedly need access to the highest-priority
element.

Examples:

-   Find the largest or smallest element efficiently.
-   Implement a priority queue.
-   Find the K largest or K smallest elements.
-   Merge K sorted lists.
-   Schedule tasks based on priority.

The root gives us the highest-priority element in constant time:

-   Max Heap: largest element.
-   Min Heap: smallest element.

------------------------------------------------------------------------

# Step 2 --- Array Representation of a Heap

A heap is a complete binary tree, so we do not need pointers or
references between nodes to represent it. We can store its elements in
an array or an `ArrayList`.

Consider this Max Heap:

``` text
          50
        /    \
      30      40
     /  \    /
   10   20  35
```

Its array representation is:

``` text
[50, 30, 40, 10, 20, 35]
```

The array stores the tree level by level, from left to right. This is
also called level-order representation.

## 2.1 Index relationships

For a node at index `i`, the formulas are:

``` java
parent(i)     = (i - 1) / 2
leftChild(i)  = 2 * i + 1
rightChild(i) = 2 * i + 2
```

For example, consider the element `30` at index `1`.

-   Parent index: `(1 - 1) / 2 = 0`
-   Left child index: `2 * 1 + 1 = 3`
-   Right child index: `2 * 1 + 2 = 4`

So:

``` text
          50                 Index 0
        /    \
      30      40             Index 1, 2
     /  \
   10   20                   Index 3, 4
```

These formulas work because the heap is stored in level order and is
complete.

## 2.2 Why use an ArrayList?

An `ArrayList` is convenient because:

-   Its size can grow dynamically.
-   Adding an element at the end is usually O(1) amortized.
-   We can access an element at any index in O(1).
-   We can calculate parent and child positions directly.

We do not need to create separate node objects or maintain left and
right pointers.

The heap is still logically a tree; the `ArrayList` is simply how we
store that tree.

## 2.3 The custom Max Heap implementation

This is the implementation we used as the basis for the lessons:

``` java
package org.example.heap;

import java.util.ArrayList;
import java.util.List;

public class Heap {

    private List<Integer> heap;

    public Heap() {
        this.heap = new ArrayList<>();
    }

    public List<Integer> getHeap() {
        return new ArrayList<>(heap);
    }

    public void insert(int value) {
        heap.add(value);
        int current = heap.size() - 1;

        while (current > 0 && heap.get(current) > heap.get(parent(current))) {
            swap(current, parent(current));
            current = parent(current);
        }
    }

    public Integer remove() {
        if (heap.isEmpty()) {
            return null;
        }

        if (heap.size() == 1) {
            return heap.removeFirst();
        }

        Integer maxValue = heap.getFirst();
        heap.set(0, heap.removeLast());
        sinkDown(0);
        return maxValue;
    }

    public void sinkDown(int index) {
        int maxIndex = index;

        while (true) {
            int leftIndex = leftChild(index);
            int rightIndex = rightChild(index);

            if (leftIndex < heap.size() && heap.get(leftIndex) > heap.get(maxIndex)) {
                maxIndex = leftIndex;
            }

            if (rightIndex < heap.size() && heap.get(rightIndex) > heap.get(maxIndex)) {
                maxIndex = rightIndex;
            }

            if (maxIndex != index) {
                swap(index, maxIndex);
                index = maxIndex;
            } else {
                return;
            }
        }
    }

    public int leftChild(int index) {
        return index * 2 + 1;
    }

    public int rightChild(int index) {
        return index * 2 + 2;
    }

    public int parent(int index) {
        return (index - 1) / 2;
    }

    public void swap(int index1, int index2) {
        int temp = heap.get(index1);
        heap.set(index1, heap.get(index2));
        heap.set(index2, temp);
    }
}
```

This implementation uses Java 21 methods `getFirst()`, `removeFirst()`
and `removeLast()`.

The next steps explain the important methods one by one.

------------------------------------------------------------------------

# Step 3 --- Insertion: Bubble Up

When inserting a new element into a heap, we have to preserve both
properties:

1.  The tree must remain complete.
2.  The heap property must remain valid.

How do we do that?

**Always insert the new element at the end of the array.**

Why? Because adding at the end preserves the complete binary tree
structure.

After inserting, the heap property might be violated. We fix it by
moving the new element upwards. This process is called **Bubble Up**,
also known as sift-up.

## 3.1 Example

Suppose we have this Max Heap:

``` text
          50
        /    \
      30      40
     /  \
   10   20
```

Array:

``` text
[50, 30, 40, 10, 20]
```

Now insert `60`.

First, add it at the end:

``` text
          50
        /    \
      30      40
     /  \    /
   10   20  60
```

The new element is at index `5`. Its parent is at index `2`, containing
`40`.

Since `60 > 40`, swap them:

``` text
          50
        /    \
      30      60
     /  \    /
   10   20  40
```

Now `60` is at index `2`. Its parent is at index `0`, containing `50`.

Since `60 > 50`, swap again:

``` text
          60
        /    \
      30      50
     /  \    /
   10   20  40
```

Now `60` is the root. We stop.

The final array is:

``` text
[60, 30, 50, 10, 20, 40]
```

## 3.2 Understand the insert method line by line

``` java
public void insert(int value) {
    heap.add(value);
    int current = heap.size() - 1;

    while (current > 0 && heap.get(current) > heap.get(parent(current))) {
        swap(current, parent(current));
        current = parent(current);
    }
}
```

**Line 1**

``` java
heap.add(value);
```

Add the new value at the end of the list. This preserves the complete
binary tree structure.

**Line 2**

``` java
int current = heap.size() - 1;
```

The newly inserted element is at the last index. We store that index in
`current`.

**The while condition**

``` java
while (current > 0 && heap.get(current) > heap.get(parent(current)))
```

There are two checks:

-   `current > 0`: We are not at the root. The root has no parent.
-   `heap.get(current) > heap.get(parent(current))`: In a Max Heap, the
    child cannot be greater than its parent.

If both conditions are true, we need to swap.

**Swap**

``` java
swap(current, parent(current));
```

Move the larger child above its parent.

**Move upwards**

``` java
current = parent(current);
```

After swapping, the inserted element has moved to its parent's position.
We update `current` and continue checking.

We stop when:

-   The element reaches the root, or
-   Its parent is already greater than or equal to it.

## 3.3 Insertion complexity

A complete binary tree with `n` elements has height O(log n).

In the worst case, the inserted element travels from the bottom to the
root.

Therefore:

-   Adding at the end: O(1) amortized.
-   Bubble Up: O(log n).
-   Overall insertion: **O(log n)**.

------------------------------------------------------------------------

# Step 4 --- Deletion: Sink Down

In a Max Heap, the root contains the maximum element.

So when we remove an element from a Max Heap, we usually remove the
root.

But removing the root directly would leave a gap and break the complete
binary tree structure.

We solve this in three steps:

1.  Save the root value because that is the value we want to return.
2.  Move the last element to the root and remove its old last position.
3.  Move the new root down until the Max Heap property is restored.

This downward movement is called **Sink Down**, also known as sift-down.

## 4.1 Example

Start with this Max Heap:

``` text
          60
        /    \
      30      50
     /  \    /
   10   20  40
```

Array:

``` text
[60, 30, 50, 10, 20, 40]
```

We want to remove `60`.

First, save the root. Then move the last element, `40`, to the root:

``` text
          40
        /    \
      30      50
     /  \
   10   20
```

Array:

``` text
[40, 30, 50, 10, 20]
```

Now the Max Heap property is violated because `40` is smaller than its
child `50`.

Compare the children:

-   Left child = `30`
-   Right child = `50`

Choose the larger child, `50`, and swap it with `40`:

``` text
          50
        /    \
      30      40
     /  \
   10   20
```

Now the heap property is valid. The final array is:

``` text
[50, 30, 40, 10, 20]
```

The removed value is `60`.

## 4.2 Why must we choose the larger child?

This is very important.

Suppose the current parent is `40`, its left child is `30`, and its
right child is `50`.

If we swap `40` with the smaller child `30`, the tree becomes:

``` text
          30
        /    \
      40      50
```

Now the parent `30` is smaller than both children. The Max Heap property
is still broken.

Instead, we must swap with the larger child, `50`:

``` text
          50
        /    \
      30      40
```

Now the parent is greater than both children.

**For a Max Heap, always swap with the larger child. For a Min Heap,
always swap with the smaller child.**

## 4.3 Understand the remove method

``` java
public Integer remove() {
    if (heap.isEmpty()) {
        return null;
    }

    if (heap.size() == 1) {
        return heap.removeFirst();
    }

    Integer maxValue = heap.getFirst();
    heap.set(0, heap.removeLast());
    sinkDown(0);
    return maxValue;
}
```

**Check whether the heap is empty**

``` java
if (heap.isEmpty()) {
    return null;
}
```

If there is nothing to remove, return `null`.

**Handle the one-element case**

``` java
if (heap.size() == 1) {
    return heap.removeFirst();
}
```

If there is only one element, remove it and return it. There is no need
to perform Sink Down.

**Save the root**

``` java
Integer maxValue = heap.getFirst();
```

In a Max Heap, the root is the maximum value. Save it because this is
what the method must return.

**Move the last element to the root**

``` java
heap.set(0, heap.removeLast());
```

This removes the last element and puts it at index `0`.

Why? It fills the root position while keeping the tree complete.

**Restore the heap property**

``` java
sinkDown(0);
```

The new root may be smaller than one of its children. Sink it down until
the heap property is restored.

**Return the removed value**

``` java
return maxValue;
```

Return the original root, not the element that was moved to the root.

## 4.4 Understand the sinkDown method

``` java
public void sinkDown(int index) {
    int maxIndex = index;

    while (true) {
        int leftIndex = leftChild(index);
        int rightIndex = rightChild(index);

        if (leftIndex < heap.size() && heap.get(leftIndex) > heap.get(maxIndex)) {
            maxIndex = leftIndex;
        }

        if (rightIndex < heap.size() && heap.get(rightIndex) > heap.get(maxIndex)) {
            maxIndex = rightIndex;
        }

        if (maxIndex != index) {
            swap(index, maxIndex);
            index = maxIndex;
        } else {
            return;
        }
    }
}
```

Let's understand the logic.

**Start with the current index**

``` java
int maxIndex = index;
```

Initially, assume the current node is the largest among itself and its
children.

**Calculate the child indexes**

``` java
int leftIndex = leftChild(index);
int rightIndex = rightChild(index);
```

Use the array formulas to find the left and right children.

**Check the left child**

``` java
if (leftIndex < heap.size() && heap.get(leftIndex) > heap.get(maxIndex)) {
    maxIndex = leftIndex;
}
```

First, make sure the left child exists. Then compare it with the current
largest candidate.

If the left child is larger, update `maxIndex`.

**Check the right child**

``` java
if (rightIndex < heap.size() && heap.get(rightIndex) > heap.get(maxIndex)) {
    maxIndex = rightIndex;
}
```

Do the same for the right child.

Notice that we compare the right child with `heap.get(maxIndex)`, not
necessarily with the original parent. This matters because the left
child might already have become the largest candidate.

**Decide whether to swap**

``` java
if (maxIndex != index) {
    swap(index, maxIndex);
    index = maxIndex;
} else {
    return;
}
```

If `maxIndex` is different from `index`, one of the children is larger
than the current node. Swap them.

Then update `index` because the element we are sinking has moved down.

If `maxIndex == index`, neither child is larger. The heap property is
satisfied, so stop.

## 4.5 Deletion complexity

In the worst case, the replacement element travels from the root to a
leaf.

The height of a complete binary tree is O(log n).

Therefore:

-   Finding the root: O(1).
-   Moving the last element to the root: O(1).
-   Sink Down: O(log n).
-   Overall removal: **O(log n)**.

------------------------------------------------------------------------

# Step 5 --- Heapify

So far, we have learned how to insert elements one at a time.

But what if we already have an array of values and want to turn it into
a heap?

For example:

``` java
[10, 30, 20, 5, 15, 40, 25]
```

This array is not currently a Max Heap.

We could insert every element one by one, but there is a more efficient
approach called **Heapify**.

Heapify converts an arbitrary array into a valid heap.

## 5.1 The key idea behind Heapify

Instead of starting from the root, we start from the bottom.

Why?

Because all leaf nodes are already valid heaps. A leaf has no children,
so it cannot violate the heap property.

We only need to fix the non-leaf nodes.

For an array of size `n`, the last non-leaf node is at:

``` java
int lastNonLeaf = n / 2 - 1;
```

We start there and move backwards towards the root, calling `sinkDown()`
at each index.

## 5.2 Why start at `n / 2 - 1`?

Consider an array of seven elements:

``` text
Index:  0  1  2  3  4  5  6
Value: 10 30 20  5 15 40 25
```

The tree looks like:

``` text
          10
        /    \
      30      20
     /  \    /  \
    5   15  40  25
```

Indexes `3`, `4`, `5`, and `6` are leaf nodes.

Indexes `0`, `1`, and `2` are non-leaf nodes.

The last non-leaf index is:

``` java
7 / 2 - 1 = 2
```

So we call `sinkDown()` in this order:

``` text
2 -> 1 -> 0
```

Why bottom-up? When we process a parent, its children have already been
processed. This means their subtrees are already valid heaps.

## 5.3 Heapify example

Start with:

``` text
[10, 30, 20, 5, 15, 40, 25]
```

Tree:

``` text
          10
        /    \
      30      20
     /  \    /  \
    5   15  40  25
```

**First: process index 2**

The value is `20`. Its children are `40` and `25`.

The larger child is `40`, so swap:

``` text
          10
        /    \
      30      40
     /  \    /  \
    5   15  20  25
```

Array:

``` text
[10, 30, 40, 5, 15, 20, 25]
```

**Second: process index 1**

The value is `30`. Its children are `5` and `15`.

It is already larger than both children, so no swap is needed.

**Third: process index 0**

The value is `10`. Its children are `30` and `40`.

The larger child is `40`, so swap:

``` text
          40
        /    \
      30      10
     /  \    /  \
    5   15  20  25
```

Now the value `10` is at index `2`. Its children are `20` and `25`.

The larger child is `25`, so swap again:

``` text
          40
        /    \
      30      25
     /  \    /  \
    5   15  20  10
```

Final array:

``` java
[40, 30, 25, 5, 15, 20, 10]
```

We now have a valid Max Heap.

## 5.4 Heapify method

Add this method to the custom `Heap` class:

``` java
public void heapify() {
    int lastNonLeaf = heap.size() / 2 - 1;

    for (int i = lastNonLeaf; i >= 0; i--) {
        sinkDown(i);
    }
}
```

That's it. We reuse the `sinkDown()` method we already implemented.

We can also add a constructor that accepts an existing list:

``` java
public Heap(List<Integer> values) {
    this.heap = new ArrayList<>(values);
    heapify();
}
```

This copies the supplied list into the heap and then converts it into a
valid heap.

## 5.5 Why is Heapify O(n), not O(n log n)?

At first, it might look like we call `sinkDown()` for multiple nodes,
and each call could take O(log n). That might suggest O(n log n).

But most nodes are close to the bottom of the tree. They can move down
only a small number of levels.

-   Roughly half the nodes are leaves and need no work.
-   Many of the remaining nodes are just above the leaves and can move
    only one level.
-   Very few nodes are near the root and can move many levels.

When we add up the work across all nodes, the total is **O(n)**.

This is why bottom-up Heapify is more efficient than inserting all `n`
elements individually, which takes O(n log n) in the worst case.

Important: **Heapify builds a heap; it does not sort the array.**

------------------------------------------------------------------------

# Step 6 --- Java PriorityQueue

Java provides a built-in class called `PriorityQueue`.

It is a queue in which elements are removed according to priority,
rather than simply following insertion order.

Java's `PriorityQueue` is implemented using a heap.

## 6.1 Default behaviour

By default, Java's `PriorityQueue` is a **Min Heap**.

``` java
PriorityQueue<Integer> pq = new PriorityQueue<>();

pq.offer(30);
pq.offer(10);
pq.offer(20);

System.out.println(pq.peek()); // 10
System.out.println(pq.poll()); // 10
System.out.println(pq.poll()); // 20
```

The smallest element has the highest priority and is at the root.

Useful methods:

  Method        Purpose                                 Typical time
  ------------- ------------------------------------- --------------
  `offer(e)`    Insert an element                           O(log n)
  `add(e)`      Insert an element                           O(log n)
  `poll()`      Remove and return the head                  O(log n)
  `peek()`      Return the head without removing it             O(1)
  `size()`      Return the number of elements                   O(1)
  `isEmpty()`   Check whether the queue is empty                O(1)

`offer()` and `add()` both insert an element. `offer()` is commonly used
with queue APIs.

`poll()` returns `null` if the queue is empty. `remove()` throws an
exception if the queue is empty.

## 6.2 How do we create a Max Heap?

Since the default `PriorityQueue` is a Min Heap, we need to provide a
reverse comparator to make it behave like a Max Heap.

``` java
PriorityQueue<Integer> pq =
        new PriorityQueue<>(Comparator.reverseOrder());
```

Now the largest element has the highest priority:

``` java
pq.offer(10);
pq.offer(30);
pq.offer(20);

System.out.println(pq.peek()); // 30
System.out.println(pq.poll()); // 30
```

Prefer `Comparator.reverseOrder()` or a safe comparator over subtraction
such as `(a, b) -> b - a`. Subtraction can overflow for large integer
values.

## 6.3 How does PriorityQueue work internally?

Java's `PriorityQueue` is also based on a binary heap.

The important difference from our implementation is its internal
storage.

Our implementation uses:

``` java
private List<Integer> heap = new ArrayList<>();
```

Java's `PriorityQueue` uses an internal array (`Object[]`) and manages
its capacity as elements are added.

The default initial capacity is 11. The internal array grows
automatically when necessary.

The underlying operations are conceptually the same:

-   `offer()` inserts at the end and performs sift-up.
-   `poll()` removes the root, moves the last element to the root, and
    performs sift-down.
-   `peek()` reads the root without removing it.

The Java implementation has additional details for capacity management,
null handling, comparators, and collection interoperability.

You can inspect the OpenJDK implementation here:

[OpenJDK PriorityQueue source
code](https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/java/util/PriorityQueue.java)

## 6.4 Important: PriorityQueue iteration is not sorted

This is a common point of confusion.

``` java
PriorityQueue<Integer> pq = new PriorityQueue<>();

pq.offer(30);
pq.offer(10);
pq.offer(20);

System.out.println(pq);
```

Do not assume that printing the queue or iterating over it will return
elements in sorted order.

A heap only guarantees that the root has the highest priority. It does
not guarantee that every other element is globally sorted.

If you need priority order, repeatedly call `poll()`:

``` java
while (!pq.isEmpty()) {
    System.out.println(pq.poll());
}
```

For a Min Heap, this prints values in ascending order.

## 6.5 Comparator fundamentals

A comparator defines the ordering or priority of objects.

The important rule for:

``` java
comparator.compare(a, b)
```

is:

  Return value   Meaning
  -------------- ---------------------------------------------------
  Negative       `a` comes before `b` in the comparator's ordering
  Zero           They are equal according to the comparator
  Positive       `a` comes after `b` in the comparator's ordering

A negative result does **not** directly mean "swap" and a positive
result does not directly mean "swap." The heap implementation uses the
comparator result to decide which element has higher priority and
whether it needs to move.

The comparator defines the ordering. The PriorityQueue's internal
sift-up and sift-down operations maintain the heap according to that
ordering.

### Natural ordering: Min Heap

``` java
PriorityQueue<Integer> pq = new PriorityQueue<>();
```

The natural ordering of integers is ascending, so the smallest integer
has the highest priority.

### Reverse ordering: Max Heap

``` java
PriorityQueue<Integer> pq =
        new PriorityQueue<>(Comparator.reverseOrder());
```

The ordering is reversed, so the largest integer has the highest
priority.

### Custom objects

Suppose we have an `Employee` class with a name and salary.

We want employees with higher salaries to come out first.

``` java
PriorityQueue<Employee> pq = new PriorityQueue<>(
    (e1, e2) -> Integer.compare(e2.getSalary(), e1.getSalary())
);
```

Why `e2` first?

Suppose:

-   `e1` has salary 50,000.
-   `e2` has salary 80,000.

The comparator evaluates:

``` java
Integer.compare(80000, 50000);
```

This returns a positive value. That tells the comparator ordering that
`e1` comes after `e2`, so `e2` has higher priority.

The queue therefore places the higher-salary employee ahead of the
lower-salary employee.

For more complex ordering, use the `Comparator` helper methods:

``` java
Comparator.comparingInt(Employee::getSalary)
        .reversed()
        .thenComparing(Employee::getName);
```

This means:

1.  Sort by salary in descending order.
2.  If salaries are equal, sort by name in ascending order.

The exact ordering is determined by the comparator, not by a simple rule
that says "swap whenever the result is positive."

------------------------------------------------------------------------

# Step 7 --- Complexity and Interview Problems

Now that we understand how heaps work and how Java's `PriorityQueue` is
used, let's connect them to common interview problems.

## 7.1 Heap operation complexity

For a heap containing `n` elements:

  Operation                         Time complexity Explanation
  ------------------------------- ----------------- --------------------------------------
  Get root / `peek()`                          O(1) The root is at index 0
  Insert / `offer()`                       O(log n) Bubble Up / sift-up
  Remove root / `poll()`                   O(log n) Sink Down / sift-down
  Heapify                                      O(n) Bottom-up construction
  Search for an arbitrary value                O(n) A heap is not globally sorted
  Get size                                     O(1) The number of elements is maintained

A heap's height is O(log n), which is why insertion and removal take
O(log n).

## 7.2 Pattern 1: Find the K Largest Elements

Suppose we have:

``` java
int[] nums = {7, 10, 4, 3, 20, 15};
int k = 3;
```

We want the three largest elements.

A useful approach is to maintain a **Min Heap of size K**.

Why a Min Heap?

Because among the three largest elements we have seen so far, the
smallest one should be easy to remove when a larger candidate appears.

Algorithm:

1.  Create a Min Heap.
2.  Iterate through the array.
3.  Add each element to the heap.
4.  If the heap size becomes greater than `k`, remove the smallest
    element.
5.  At the end, the heap contains the K largest elements.

Example:

``` text
Input: [7, 10, 4, 3, 20, 15]
k = 3
```

After processing all elements, the heap contains:

``` text
[10, 15, 20]
```

The three largest values are `10`, `15`, and `20`.

Java implementation:

``` java
public static List<Integer> kLargest(int[] nums, int k) {
    PriorityQueue<Integer> minHeap = new PriorityQueue<>();

    for (int num : nums) {
        minHeap.offer(num);

        if (minHeap.size() > k) {
            minHeap.poll();
        }
    }

    return new ArrayList<>(minHeap);
}
```

Complexity:

-   Each insertion/removal costs O(log k), because the heap contains at
    most `k + 1` elements.
-   We process `n` elements.
-   Overall: **O(n log k)** time and **O(k)** extra space.

## 7.3 Pattern 2: Find the K Smallest Elements

Now suppose we want the three smallest elements from the same array:

``` java
int[] nums = {7, 10, 4, 3, 20, 15};
int k = 3;
```

This time, use a **Max Heap of size K**.

Why a Max Heap?

Because among the three smallest elements we have seen so far, the
largest one should be easy to remove when a smaller candidate appears.

Algorithm:

1.  Create a Max Heap.
2.  Iterate through the array.
3.  Add each element.
4.  If the heap size becomes greater than `k`, remove the largest
    element.
5.  At the end, the heap contains the K smallest elements.

The answer is:

``` text
[3, 4, 7]
```

Java implementation:

``` java
public static List<Integer> kSmallest(int[] nums, int k) {
    PriorityQueue<Integer> maxHeap =
            new PriorityQueue<>(Comparator.reverseOrder());

    for (int num : nums) {
        maxHeap.offer(num);

        if (maxHeap.size() > k) {
            maxHeap.poll();
        }
    }

    return new ArrayList<>(maxHeap);
}
```

Complexity:

-   Time: **O(n log k)**.
-   Extra space: **O(k)**.

Remember the pattern:

  Problem      Heap to maintain   Remove when size exceeds K
  ------------ ------------------ ----------------------------
  K largest    Min Heap           Smallest
  K smallest   Max Heap           Largest

This is one of the most useful heap patterns in interviews.

## 7.4 Pattern 3: Top K Frequent Elements

Suppose we have:

``` java
int[] nums = {1, 1, 1, 2, 2, 3};
int k = 2;
```

We want the two most frequent values.

First, use a HashMap to count the frequency of every number.

``` text
1 -> 3
2 -> 2
3 -> 1
```

Then use a Min Heap based on frequency.

Why a Min Heap?

We only want the K most frequent elements. The smallest frequency among
the current candidates should be at the root, so we can remove it when a
better candidate appears.

High-level algorithm:

1.  Count frequencies using a HashMap.
2.  Create a Min Heap ordered by frequency.
3.  Add each number and its frequency.
4.  If the heap size exceeds `k`, remove the entry with the lowest
    frequency.
5.  The remaining entries are the K most frequent elements.

For a map entry, the comparator can be based on its value (the
frequency):

``` java
PriorityQueue<Map.Entry<Integer, Integer>> minHeap =
        new PriorityQueue<>(
            Comparator.comparingInt(Map.Entry::getValue)
        );
```

The frequency map takes O(n) space in the worst case. The heap contains
at most K entries.

Typical complexity: **O(n + m log k)**, where `m` is the number of
distinct values and `m <= n`. This is commonly expressed as O(n log k)
as a convenient upper bound.

## 7.5 Pattern 4: Merge K Sorted Lists

Imagine we have several sorted lists:

``` text
List 1: 1 -> 4 -> 7
List 2: 2 -> 5 -> 8
List 3: 3 -> 6 -> 9
```

We want one sorted list containing all elements.

A Min Heap is useful because we need to repeatedly find the smallest
currently available element across all lists.

High-level algorithm:

1.  Add the first element of each non-empty list to a Min Heap.
2.  Remove the smallest element.
3.  Add it to the result.
4.  If that element came from a list that has more elements, add the
    next element from that list.
5.  Repeat until the heap is empty.

If there are `k` lists and `N` total elements, the heap contains at most
`k` elements.

Typical complexity: **O(N log k)** time and **O(k)** auxiliary heap
space, excluding the output.

## 7.6 Pattern 5: Task Scheduling and Priority Processing

A PriorityQueue is useful whenever tasks must be processed according to
priority rather than arrival order.

For example:

-   Process the most urgent task first.
-   Process the task with the earliest deadline.
-   Always select the job with the smallest remaining processing time.
-   Simulate events in chronological order.

The comparator determines what "highest priority" means for the problem.

For example, to process the task with the earliest deadline first, a Min
Heap ordered by deadline is a natural choice.

## 7.7 Pattern 6: Heap Sort

Heap Sort is a sorting algorithm that uses a heap.

For ascending order, we can use a Max Heap.

The high-level process is:

1.  Build a Max Heap from the array.
2.  The largest element is at the root.
3.  Swap the root with the last element in the heap.
4.  Reduce the heap's active size by one.
5.  Sink down the new root to restore the Max Heap property.
6.  Repeat until the active heap contains one element.

Why does this sort the array?

Each time, we move the largest remaining element to the end of the
array. The sorted section grows from right to left.

Complexity:

-   Build Max Heap: O(n).
-   Repeatedly remove the maximum: O(n log n).
-   Overall: **O(n log n)**.
-   In-place implementation: **O(1)** auxiliary space.
-   Heap Sort is not stable.

The key idea is that Heap Sort repeatedly places the current maximum in
its final sorted position.

------------------------------------------------------------------------

# 8 --- Quick Revision: Which Heap Should I Use?

This is a useful decision table for interviews.

  -----------------------------------------------------------------------
  What do you need?       Heap choice             Why?
  ----------------------- ----------------------- -----------------------
  Repeatedly get the      Max Heap                Largest is at the root
  largest element                                 

  Repeatedly get the      Min Heap                Smallest is at the root
  smallest element                                

  K largest elements      Min Heap of size K      Remove the smallest
                                                  among current
                                                  candidates

  K smallest elements     Max Heap of size K      Remove the largest
                                                  among current
                                                  candidates

  K most frequent         Usually Min Heap of     Remove the lowest
  elements                size K                  frequency

  Merge K sorted lists    Min Heap                Get the smallest
                                                  current list element

  Earliest deadline first Min Heap by deadline    Earliest deadline is at
                                                  the root

  Highest salary first    Max-priority ordering   Highest salary is at
                          by salary               the root
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 9 --- Common Mistakes and Important Reminders

1.  **A heap is not a sorted array.** Only the parent-child heap
    property is guaranteed.
2.  **Always insert at the end.** This preserves the complete binary
    tree structure.
3.  **For Max Heap insertion, bubble up while the child is greater than
    its parent.**
4.  **For Max Heap deletion, choose the larger child during Sink Down.**
5.  **For Min Heap deletion, choose the smaller child during Sink
    Down.**
6.  **Heapify starts at the last non-leaf node, `n / 2 - 1`, and moves
    backwards.**
7.  **Heapify is O(n), not O(n log n).**
8.  **Java's default PriorityQueue is a Min Heap.**
9.  **Use `Comparator.reverseOrder()` for a Max Heap of integers.**
10. **A comparator defines ordering; it does not directly tell the heap
    to swap.**
11. **Printing or iterating over a PriorityQueue does not guarantee
    sorted order.** Repeatedly poll to retrieve elements in priority
    order.
12. **For K largest, use a Min Heap of size K.**
13. **For K smallest, use a Max Heap of size K.**

------------------------------------------------------------------------

# 10 --- Suggested Practice Problems

Once the concepts above are comfortable, practise problems in this
order:

1.  **Kth Largest Element in an Array** --- LeetCode 215
2.  **Top K Frequent Elements** --- LeetCode 347
3.  **K Closest Points to Origin** --- LeetCode 973
4.  **Find Median from Data Stream** --- LeetCode 295
5.  **Merge K Sorted Lists** --- LeetCode 23
6.  **Task Scheduler** --- LeetCode 621

Try to identify these things before coding each problem:

-   Do I need the smallest or largest element repeatedly?
-   Should I use a Min Heap or Max Heap?
-   Can I keep the heap limited to K elements?
-   What should the comparator prioritise?
-   What are the time and space complexities?

------------------------------------------------------------------------

# Final Mental Model

A heap is a **complete binary tree with a priority rule**.

-   The array stores the tree level by level.
-   Insertion adds at the end and uses Bubble Up.
-   Deletion removes the root, moves the last element to the root, and
    uses Sink Down.
-   Heapify builds a heap efficiently from an existing array.
-   Java's PriorityQueue gives us a ready-made heap implementation.
-   Comparators define priority for custom ordering.
-   Interview problems often become easier once we recognise whether we
    need a Min Heap or a Max Heap.

The most important thing is not memorising the code. Understand **why**
we insert at the end, why we swap with the larger or smaller child, and
why a heap is useful when we repeatedly need the next highest-priority
element.
