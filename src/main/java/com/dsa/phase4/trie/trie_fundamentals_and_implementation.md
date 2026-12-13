# Trie Fundamentals and Java Implementation

A step-by-step study guide covering the Trie fundamentals and the basic
Java implementation learned so far.

> Scope: This document covers the Trie structure, its node
> representation, and the three core operations: `insert()`, `search()`,
> and `startsWith()`. Wildcard searching, Trie + backtracking, and
> prefix-based applications will be added after we study those concepts.

------------------------------------------------------------------------

# Step 1 --- Understanding a Trie

## 1.1 What is a Trie?

A **Trie** (pronounced "try") is a tree-based data structure used to
store and retrieve strings, especially when multiple strings share
common prefixes.

Unlike a normal tree where nodes usually store complete values, a Trie
represents a string character by character.

For example, suppose we want to store:

``` text
cat
car
care
dog
```

The words `cat`, `car`, and `care` share the prefix `ca`.

A Trie stores that common prefix only once and allows the words to
branch from the shared path. The complete structure for these words is:

``` text
                 root
                /    \
               c      d
               |      |
               a      o
             /   \     |
            t     r    g
           (end)  |   (end)
                  e
                 (end)
```

The exact structure is:

-   `root -> c -> a -> t` represents `"cat"`.
-   `root -> c -> a -> r` represents `"car"`.
-   `root -> c -> a -> r -> e` represents `"care"`.
-   `root -> d -> o -> g` represents `"dog"`.

The path for `car` is reused when storing `care`.

**Important:** A Trie does not store every word as a separate,
independent character sequence. It shares nodes for common prefixes.

## 1.2 Why do we need a Trie?

Suppose we store words in an `ArrayList<String>`:

``` java
List<String> words = new ArrayList<>();

words.add("cat");
words.add("car");
words.add("care");
words.add("dog");
```

If we want to check whether `"care"` exists, we may have to compare the
query against multiple stored words. A normal list does not organise the
strings by their prefixes.

A `HashSet<String>` improves exact word lookup:

``` java
Set<String> words = new HashSet<>();

words.add("cat");
words.add("car");
words.add("care");
words.add("dog");

words.contains("care"); // true
```

A HashSet is excellent for exact lookups, but it does not naturally
expose the shared prefix structure. For example, finding all words that
start with `"ca"` generally requires checking the stored words.

A Trie organises strings around their prefixes. This makes prefix-based
operations natural because we can follow the prefix path directly.

  Data structure   Exact word lookup                       Prefix-based organisation
  ---------------- --------------------------------------- -----------------------------
  `ArrayList`      Requires scanning in the general case   No
  `HashSet`        Average O(1)                            No direct prefix traversal
  Trie             O(L), where L is query length           Yes, O(L) to reach a prefix

A Trie is particularly useful when a problem involves:

-   Checking whether a word exists.
-   Checking whether any stored word starts with a prefix.
-   Finding words that share prefixes.
-   Building autocomplete or dictionary-style functionality.

## 1.3 The most important idea: a word can also be a prefix

Consider these two stored words:

``` text
app
apple
```

Their Trie path is:

``` text
root -> a -> p -> p -> l -> e
                  ^
                  |
             "app" ends here
```

The node representing the second `p` is both:

-   The end of the word `"app"`.
-   An intermediate node on the path to `"apple"`.

Therefore, simply reaching a node does not tell us whether a complete
word ends there.

We need a boolean marker on every node:

``` java
boolean isEndOfWord;
```

-   `true`: A complete inserted word ends at this node.
-   `false`: The node is only part of a path, or a longer word continues
    through it.

This marker is essential for implementing exact word search correctly.

------------------------------------------------------------------------

# Step 2 --- Trie Node and Java Representation

## 2.1 What does a Trie node contain?

For a Trie containing lowercase English letters (`a` to `z`), each node
needs:

1.  An array of 26 child references.
2.  A boolean indicating whether a word ends at that node.

``` java
class TrieNode {
    TrieNode[] children = new TrieNode[26];
    boolean isEndOfWord;
}
```

Each array position represents one lowercase English letter:

  Character     Array index
  ----------- -------------
  `a`                     0
  `b`                     1
  `c`                     2
  ...                   ...
  `z`                    25

We calculate the index using:

``` java
int index = ch - 'a';
```

For example:

``` java
char ch = 'c';
int index = ch - 'a'; // 2
```

This works because Java stores characters using numeric character
values, and lowercase English letters have consecutive values.

## 2.2 Why does every node have its own children array?

Each node represents a position in the Trie. From that position, a word
can continue with different characters.

For example, after the prefix `"ca"`, we may have:

``` text
              a
             / \
            t   r
```

The node for `a` needs to hold references to both:

-   The child representing `t`.
-   The child representing `r`.

That is why every Trie node owns its own `children` array.

The array is not shared globally. Each node has a separate array
describing the possible next characters from that particular node.

## 2.3 What does `null` mean?

Initially, all 26 positions in a newly created children array are
`null`.

For example:

``` java
TrieNode node = new TrieNode();

node.children[2] == null; // true initially
```

This means that there is currently no child for character `c` from this
particular node.

It does **not** mean that the character `c` does not exist anywhere in
the Trie. The check is always relative to the current node.

When we create a child:

``` java
node.children[2] = new TrieNode();
```

the `c` position now points to a new node.

## 2.4 Why do we need a root node?

Every Trie starts from a root node.

``` java
private TrieNode root;
```

The root:

-   Is the entry point for every operation.
-   Does not represent an actual character.
-   Provides the starting position from which we traverse each word.

For a word such as `"cat"`, traversal begins at the root and follows:

``` text
root -> c -> a -> t
```

The root itself is not the `c` node. The `c` node is stored in the
root's children array.

------------------------------------------------------------------------

# Step 3 --- Complete Basic Trie Implementation

The following implementation supports lowercase English letters (`a` to
`z`).

It contains:

-   `TrieNode`
-   `root`
-   `insert()`
-   `search()`
-   `startsWith()`

``` java
public class Trie {

    private static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEndOfWord;
    }

    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String word) {
        TrieNode current = root;

        for (char ch : word.toCharArray()) {
            int index = ch - 'a';

            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }

            current = current.children[index];
        }

        current.isEndOfWord = true;
    }

    public boolean search(String word) {
        TrieNode current = root;

        for (char ch : word.toCharArray()) {
            int index = ch - 'a';

            if (current.children[index] == null) {
                return false;
            }

            current = current.children[index];
        }

        return current.isEndOfWord;
    }

    public boolean startsWith(String prefix) {
        TrieNode current = root;

        for (char ch : prefix.toCharArray()) {
            int index = ch - 'a';

            if (current.children[index] == null) {
                return false;
            }

            current = current.children[index];
        }

        return true;
    }
}
```

The next steps explain each operation and why it works.

------------------------------------------------------------------------

# Step 4 --- Insertion: `insert()`

## 4.1 What should insertion do?

Suppose we want to insert:

``` text
cat
car
care
```

For each character, we need to:

1.  Calculate the corresponding child-array index.
2.  Check whether that child already exists.
3.  Create a new node if it does not exist.
4.  Move to that child.
5.  After processing the complete word, mark the final node as the end
    of a word.

The important rule is:

**Reuse an existing node when the prefix already exists. Create a node
only when the required path is missing.**

## 4.2 Example: Insert `"cat"`

Initially, the Trie contains only the root.

``` text
root
```

We process the characters one by one.

**First character: `c`**

-   Calculate `c - 'a'`, which gives index `2`.
-   Check `root.children[2]`.
-   It is `null`, so create a new node.
-   Move `current` to that node.

**Second character: `a`**

-   Calculate index `0`.
-   Check the current node's `children[0]`.
-   It is `null`, so create a new node.
-   Move to it.

**Third character: `t`**

-   Calculate index `19`.
-   Create the child if it does not exist.
-   Move to it.

After processing all characters, mark the final node:

``` java
current.isEndOfWord = true;
```

The Trie now represents `"cat"`:

``` text
root
 |
 c
 |
 a
 |
 t
 |
(end)
```

## 4.3 Example: Insert `"car"`

Now insert `"car"`.

The traversal starts again from the root.

-   `c` already exists, so reuse it.
-   `a` already exists, so reuse it.
-   `r` does not exist under the `a` node, so create it.
-   Mark the `r` node as the end of a word.

The structure becomes:

``` text
          root
            |
            c
            |
            a
           / \
          t   r
         (end)(end)
```

Notice that we did not create another `c` or `a` node.

The common prefix is shared.

## 4.4 Understand the `insert()` method line by line

``` java
public void insert(String word) {
    TrieNode current = root;

    for (char ch : word.toCharArray()) {
        int index = ch - 'a';

        if (current.children[index] == null) {
            current.children[index] = new TrieNode();
        }

        current = current.children[index];
    }

    current.isEndOfWord = true;
}
```

**Start from the root**

``` java
TrieNode current = root;
```

Every insertion starts from the root because the Trie represents all
words from a common starting point.

`current` is simply a reference used to traverse the Trie. Moving it
does not remove or modify other child references.

**Process each character**

``` java
for (char ch : word.toCharArray()) {
```

We process the word one character at a time.

**Calculate the child index**

``` java
int index = ch - 'a';
```

Convert the character into an array index between `0` and `25`.

**Create a missing node**

``` java
if (current.children[index] == null) {
    current.children[index] = new TrieNode();
}
```

If the required child does not exist from the current node, create it.

If it already exists, reuse it. This is how common prefixes are shared.

**Move to the child**

``` java
current = current.children[index];
```

Move the traversal reference to the node representing the character we
just processed.

This does not discard the other children of the previous node. They
remain connected to the Trie.

**Mark the end of the word**

``` java
current.isEndOfWord = true;
```

After every character has been processed, the current node represents
the end of the inserted word.

We mark it so that exact search can distinguish a complete word from a
prefix.

## 4.5 Insertion complexity

Let `L` be the length of the word being inserted.

We process each character exactly once.

For every character, we perform:

-   One array-index calculation.
-   One child lookup.
-   At most one node creation.
-   One reference update.

Each of these operations takes O(1) time.

Therefore:

-   Time complexity: **O(L)**.
-   Worst-case additional space for newly created nodes: **O(L)**.

The O(L) additional space occurs when the inserted word requires an
entirely new path. If some or all of its prefix already exists, fewer
nodes are created.

------------------------------------------------------------------------

# Step 5 --- Exact Search: `search()`

## 5.1 What should search do?

Suppose the Trie contains:

``` text
cat
car
care
dog
```

Now consider these queries:

  Query    Expected result   Reason
  -------- ----------------- -------------------------------------
  `cat`    `true`            Complete word exists
  `car`    `true`            Complete word exists
  `care`   `true`            Complete word exists
  `ca`     `false`           Path exists, but no word ends there
  `cab`    `false`           Required path does not exist
  `do`     `false`           Path exists, but no word ends there

This highlights an important distinction:

**Finding the path is not enough. The final node must also have
`isEndOfWord == true`.**

## 5.2 Understand the `search()` method line by line

``` java
public boolean search(String word) {
    TrieNode current = root;

    for (char ch : word.toCharArray()) {
        int index = ch - 'a';

        if (current.children[index] == null) {
            return false;
        }

        current = current.children[index];
    }

    return current.isEndOfWord;
}
```

**Start from the root**

``` java
TrieNode current = root;
```

Search always begins at the root.

**Traverse each character**

``` java
for (char ch : word.toCharArray()) {
```

We follow the path corresponding to the query.

**Check whether the required child exists**

``` java
if (current.children[index] == null) {
    return false;
}
```

If the child is missing, the complete path cannot exist. We can return
`false` immediately.

**Move to the next node**

``` java
current = current.children[index];
```

If the child exists, follow it and continue.

**Check the final node**

``` java
return current.isEndOfWord;
```

After consuming every character, check whether a complete word ends at
the current node.

This final check is what makes `search()` an exact word search rather
than merely a prefix search.

## 5.3 Why do we check `isEndOfWord` only after the loop?

Suppose the Trie contains:

``` text
app
apple
```

The node for the final `p` in `"app"` has:

``` java
isEndOfWord = true;
```

But `"apple"` continues from that same node.

Now suppose we search for `"apple"`.

When traversal reaches the node for `"app"`, the marker is already
`true`. However, we still have two more characters to process: `l` and
`e`.

If we returned `true` immediately upon seeing an intermediate
`isEndOfWord`, searching for `"apple"` could incorrectly stop at
`"app"`.

Therefore, we must:

1.  Consume every character in the requested word.
2.  Check `isEndOfWord` only at the final node.

## 5.4 Search complexity

Let `L` be the length of the query word.

We traverse at most `L` characters, and each child lookup takes O(1)
time.

Therefore:

-   Time complexity: **O(L)**.
-   Auxiliary space: **O(1)** for the traversal itself.

The implementation above uses `toCharArray()`, which creates a temporary
character array of length `L`. If we count that temporary allocation,
the method uses O(L) additional space. Using an indexed loop with
`word.charAt(i)` avoids that temporary array and keeps the traversal's
auxiliary space O(1).

------------------------------------------------------------------------

# Step 6 --- Prefix Search: `startsWith()`

## 6.1 What should `startsWith()` do?

Unlike `search()`, `startsWith()` does not require the final node to
mark the end of a complete word.

It only checks whether the requested prefix path exists.

Suppose the Trie contains:

``` text
apple
application
apply
bat
ball
```

Consider these queries:

  Prefix    Expected result   Reason
  --------- ----------------- -------------------------
  `app`     `true`            The path exists
  `appl`    `true`            The path exists
  `apple`   `true`            The path exists
  `apz`     `false`           The path does not exist
  `ba`      `true`            The path exists
  `cat`     `false`           The path does not exist

Notice that `"app"` returns `true` even if we have not inserted `"app"`
as a complete word.

That is intentional. We are checking the existence of a prefix, not a
complete word.

## 6.2 Understand the `startsWith()` method line by line

``` java
public boolean startsWith(String prefix) {
    TrieNode current = root;

    for (char ch : prefix.toCharArray()) {
        int index = ch - 'a';

        if (current.children[index] == null) {
            return false;
        }

        current = current.children[index];
    }

    return true;
}
```

The traversal is almost identical to `search()`.

**Start from the root**

``` java
TrieNode current = root;
```

**Process each character**

``` java
for (char ch : prefix.toCharArray()) {
```

We follow the prefix one character at a time.

**Check whether the child exists**

``` java
if (current.children[index] == null) {
    return false;
}
```

If any required child is missing, the prefix does not exist in the Trie.

**Move to the child**

``` java
current = current.children[index];
```

Continue traversing the prefix.

**Return true after consuming the entire prefix**

``` java
return true;
```

If we successfully traverse every character, the prefix exists.

There is no need to inspect `isEndOfWord`.

## 6.3 Why is `startsWith()` different from `search()`?

Both methods follow the same character-by-character traversal.

The difference is their final condition:

  -----------------------------------------------------------------------
  Method                              What must be true at the final
                                      node?
  ----------------------------------- -----------------------------------
  `search(word)`                      `isEndOfWord` must be `true`

  `startsWith(prefix)`                The node must be reachable; no end
                                      marker is required
  -----------------------------------------------------------------------

This is the central distinction between exact word search and prefix
search.

## 6.4 Prefix search complexity

Let `L` be the length of the prefix.

We traverse at most `L` characters, and every child lookup takes O(1)
time.

Therefore:

-   Time complexity: **O(L)**.
-   Auxiliary space: **O(1)** for traversal, excluding the temporary
    array created by `toCharArray()`.

------------------------------------------------------------------------

# Step 7 --- Complete Operation Complexity

Let:

-   `L` = length of the word or prefix being processed.
-   `N` = total number of nodes in the Trie.
-   `A` = alphabet size. In our implementation, `A = 26`.

  Operation                Time complexity                     Additional space
  ---------------------- ----------------- ------------------------------------
  Create a Trie                       O(1)   O(A) for the root's children array
  `insert(word)`                      O(L)        O(L) worst case for new nodes
  `search(word)`                      O(L)                 O(1) traversal space
  `startsWith(prefix)`                O(L)                 O(1) traversal space

## 7.1 Overall Trie space complexity

Every node contains:

-   An array of 26 child references.
-   One boolean marker.

If the Trie contains `N` nodes, the children arrays require O(26N)
space.

Since the alphabet size is fixed at 26:

``` text
O(26N) = O(N)
```

So the space complexity of the Trie is **O(N)** for this fixed-alphabet
implementation.

Another way to express the bound is O(A × N), where `A` is the alphabet
size. This form is useful when discussing a variable-sized alphabet.

The actual number of nodes depends on how many distinct prefixes exist
across all inserted words. Shared prefixes reduce the number of nodes
required.

------------------------------------------------------------------------

# Step 8 --- Important Implementation Decisions and Edge Cases

## 8.1 Why do we reuse existing nodes?

When inserting `"cat"` and then `"car"`, the path for `"ca"` already
exists.

We should reuse it instead of creating duplicate nodes.

This is the main reason a Trie can share common prefixes.

## 8.2 Why do we need `isEndOfWord`?

A node may represent:

-   A complete word.
-   A prefix of a longer word.
-   Both a complete word and a prefix of a longer word.

The marker distinguishes these cases.

Without it, exact search could incorrectly treat every reachable prefix
as a complete word.

## 8.3 Why does moving `current` not remove other children?

Consider:

``` java
current = current.children[index];
```

This only changes which node the local variable `current` references.

It does not modify the previous node's children array.

For example, if a node has children for both `t` and `r`, moving
`current` to `t` does not remove the `r` child. Both references remain
stored in the parent node.

## 8.4 Inserting the same word more than once

Suppose we insert `"cat"` twice.

On the second insertion:

-   The `c`, `a`, and `t` nodes already exist.
-   No new nodes are required.
-   The final node is marked `isEndOfWord = true` again.

The Trie remains unchanged structurally. Inserting the same word
repeatedly does not create duplicate paths.

## 8.5 Inserting a word that is already a prefix of another word

Suppose we first insert `"apple"` and then insert `"app"`.

The path for `"app"` already exists.

We simply mark the node at the end of `"app"`:

``` java
current.isEndOfWord = true;
```

The existing path to `"apple"` remains intact.

The same logic works in the opposite order: inserting `"app"` first and
then `"apple"` reuses the existing `"app"` path and extends it.

## 8.6 Empty strings

With the implementation shown:

-   Inserting `""` marks the root as an end-of-word node.
-   Searching for `""` returns the root's `isEndOfWord` value.
-   `startsWith("")` returns `true`, because the empty prefix requires
    no traversal.

Many interview problems constrain inputs to non-empty strings, but it is
useful to understand what this implementation does if an empty string is
provided.

## 8.7 Character-set assumption

This implementation uses:

``` java
TrieNode[] children = new TrieNode[26];
int index = ch - 'a';
```

It therefore assumes every input character is a lowercase English letter
from `a` to `z`.

Uppercase letters, digits, spaces, or other characters are not supported
by this mapping without additional handling.

A `HashMap<Character, TrieNode>` can be used instead when the set of
possible characters is not fixed or when we want to store only the
children that actually exist. That is an alternative representation; the
implementation in this guide uses a fixed 26-element array.

------------------------------------------------------------------------

# Step 9 --- Quick Revision

## 9.1 Core structure

``` java
class TrieNode {
    TrieNode[] children = new TrieNode[26];
    boolean isEndOfWord;
}
```

-   Each node represents a position in the Trie.
-   Each child-array index represents a possible next character.
-   `null` means that the corresponding child does not exist from the
    current node.
-   `isEndOfWord` identifies whether a complete word ends at that node.
-   The root is the entry point and does not represent a character.

## 9.2 Core operations

  -----------------------------------------------------------------------
  Operation               Main idea               Final condition
  ----------------------- ----------------------- -----------------------
  `insert(word)`          Create missing nodes    Mark final node as word
                          and reuse existing      end
                          paths                   

  `search(word)`          Traverse the complete   Return
                          query path              `current.isEndOfWord`

  `startsWith(prefix)`    Traverse the complete   Return `true` if
                          prefix path             traversal succeeds
  -----------------------------------------------------------------------

## 9.3 Complexity to remember

-   Insert: O(L).
-   Exact search: O(L).
-   Prefix search: O(L).
-   Trie storage with a fixed 26-character alphabet: O(N), where `N` is
    the number of nodes.

## 9.4 Common mistakes

1.  **Treating every reachable path as a complete word.** A path may
    represent only a prefix. Check `isEndOfWord` for exact search.
2.  **Checking `isEndOfWord` too early.** In exact search, inspect it
    only after consuming the entire query.
3.  **Creating a new node for every character unconditionally.** Reuse
    an existing child when it is already present.
4.  **Assuming `null` means the character is absent everywhere.** It
    means the child is absent from the current node.
5.  **Confusing `search()` with `startsWith()`.** Exact search checks
    the end marker; prefix search only checks whether the path exists.
6.  **Assuming the root represents the first character.** The root is an
    empty starting node; the first character is one of its children.
7.  **Forgetting the character-set assumption.** `ch - 'a'` is valid for
    lowercase English letters only.

------------------------------------------------------------------------

# Final Mental Model

A Trie is a **tree of shared character paths**.

-   Every word is represented by a path starting from the root.
-   Each edge corresponds to a character.
-   Common prefixes reuse the same nodes.
-   Every node has references to its possible next characters.
-   `isEndOfWord` tells us whether a complete word ends at a node.
-   `insert()` creates missing nodes and reuses existing ones.
-   `search()` follows the complete word and checks the final end
    marker.
-   `startsWith()` only checks whether the prefix path exists.

The most important distinction to remember is:

**`search()` asks: "Does this complete word exist?"**

**`startsWith()` asks: "Does this character path exist?"**

Understand that distinction, and the basic Trie implementation becomes
straightforward.

------------------------------------------------------------------------

# Remaining Trie Topics in the Study Roadmap

The current document covers the fundamentals and basic implementation.
The following concepts are still part of the planned Trie study and are
intentionally not explained here yet:

1.  **Wildcard searching** --- searching when a character can match
    multiple possible children.
2.  **Trie + backtracking** --- using Trie prefix traversal while
    exploring a board.
3.  **Prefix-based applications** --- using valid prefixes to build or
    select words.

We will extend this same handbook as those concepts are studied.
