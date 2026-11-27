package com.dsa.phase4.binaryTree;

import java.util.ArrayList;
import java.util.List;

public class BinaryTreePaths {
    public int pathSum(TreeNode root, int targetSum) {
        List<List<Integer>> res = binaryTreePaths(root, new ArrayList<>(), new ArrayList<>());
        int count = 0;

        for (List<Integer> list : res) {
            int sum = 0;
            for (Integer integer : list) {
                System.out.print(integer + " ");
                sum += integer;
                if (sum > targetSum) {
                    sum = 0;
                }
                if (sum == targetSum) {
                    count++;
                    sum = 0;
                }
            }
            System.out.println();
        }
        return count;
    }

    public List<List<Integer>> binaryTreePaths(TreeNode root, List<List<Integer>> res, List<Integer> path) {
        if (root.left == null && root.right == null) {
            path.add(root.val);
            res.add(new ArrayList<>(path));
            path.removeLast();
            return res;
        }

        path.add(root.val);
        if (root.left != null) {
            binaryTreePaths(root.left, res, path);
        }
        if (root.right != null) {
            binaryTreePaths(root.right, res, path);
        }

        path.removeLast();
        return res;
    }
}
