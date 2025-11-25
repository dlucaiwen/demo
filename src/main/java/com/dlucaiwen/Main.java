package com.dlucaiwen;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
//        Scanner in = new Scanner(new BufferedInputStream(System.in));
//        PrintWriter out = new PrintWriter(System.out);
//        out.close();
        PrintArray printArray = new PrintArray();
        printArray.PrintArrayTwo();

    }

    public class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;
        int depth;

        TreeNode() {
        }

        TreeNode(int val) {
            this.val = val;
        }

        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    class Solution {
        //层序遍历
        public List<List<Integer>> levelOrder(TreeNode root) {
            if (root == null) return new ArrayList<>();
            root.depth = 1;
            Queue<TreeNode> queue = new LinkedList<>();
            queue.add(root);
            HashMap<Integer, List<Integer>> map = new HashMap<>();
            while (!queue.isEmpty()) {
                TreeNode t = queue.poll();
                map.computeIfAbsent(t.depth, k -> new ArrayList<>()).add(t.val);
                if (t.left != null) {
                    t.left.depth = t.depth + 1;
                    queue.add(t.left);
                }
                if (t.right != null) {
                    t.right.depth = t.depth + 1;
                    queue.add(t.right);
                }
            }
            return map.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue).collect(Collectors.toList());
        }

        //中序遍历
        public int kthSmallest(TreeNode root, int k) {
            Deque<TreeNode> stack = new ArrayDeque<>();
            while (root != null || !stack.isEmpty()) {
                while (root != null) {
                    stack.push(root);
                    root = root.left;
                }
                root = stack.pop();
                if (--k == 0) {
                    return root.val;
                }
                root = root.right;
            }
            return root.val;
        }

        //右视图
        public List<Integer> rightSideView(TreeNode root) {
            List<List<Integer>> lists = levelOrder(root);
            return lists.stream().map(list -> list.get(list.size() - 1)).collect(Collectors.toList());
        }

        //二叉树展开
        public void flatten(TreeNode root) {
            ArrayList<TreeNode> list = new ArrayList<>();
            dfsFlatten(root, list);
            for (int i = 1; i < list.size(); i++) {
                TreeNode pre = list.get(i - 1);
                TreeNode cur = list.get(i);
                pre.left = null;
                pre.right = cur;
            }
        }

        private void dfsFlatten(TreeNode root, ArrayList<TreeNode> list) {
            if (root == null) return;
            list.add(root);
            dfsFlatten(root.left, list);
            dfsFlatten(root.right, list);
        }

        //从前序与中序遍历序列构造二叉树
        public TreeNode buildTree(int[] preorder, int[] inorder) {
            int n = preorder.length;
            if (n == 0) {
                return null;
            }
            Map<Integer, Integer> map = new HashMap<>();
            for (int i = 0; i < inorder.length; i++) {
                map.put(inorder[i], i);
            }
            return dfsBuildTree(preorder, 0, n - 1, inorder, 0, n - 1, map);
        }

        private TreeNode dfsBuildTree(int[] preorder, int preStart, int preEnd, int[] inorder, int inStart, int inEnd, Map<Integer, Integer> map) {
            if (preStart > preEnd || inStart > inEnd) {
                return null;
            }
            TreeNode root = new TreeNode(preorder[preStart]);
            int index = map.get(root.val);
            root.left = dfsBuildTree(preorder, preStart + 1, preStart + index - inStart, inorder, inStart, index - 1, map);
            root.right = dfsBuildTree(preorder, preStart + index - inStart + 1, preEnd, inorder, index + 1, inEnd, map);
            return root;
        }

        //路径总和 III
        int pathSumCnt = 0;

        public int pathSum(TreeNode root, int targetSum) {
            Map<Long, Integer> map = new HashMap<>();
            map.put(0L, 1);
            dfsPathSum(root, targetSum, 0L, map);
            return pathSumCnt;
        }

        private void dfsPathSum(TreeNode root, int targetSum, long s, Map<Long, Integer> map) {
            if (root == null) return;
            s += root.val;
            pathSumCnt += map.getOrDefault(s - targetSum, 0);
            map.merge(s, 1, Integer::sum);
            dfsPathSum(root.left, targetSum, s, map);
            dfsPathSum(root.right, targetSum, s, map);
            map.merge(s, -1, Integer::sum);
        }


    }

    public static class PrintArray {
        private static volatile boolean ok = true;
        private static final Object lock = new Object();
        static char[] c1 = new char[]{'0', '1', '2', '3', '4', '5'};
        static char[] c2 = new char[]{'a', 'b', 'c', 'd'};
        static char[] c3 = new char[]{'A', 'B', 'C'};

        public static void PrintArrayOne() {

            Thread t1 = new Thread(
                    () -> {
                        for (int i = 0; i < c1.length; i++) {
                            synchronized (lock) {
                                while (!ok) {
                                    try {
                                        lock.wait();
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                System.out.println(c1[i]);
                                ok = false;
                                lock.notifyAll();
                            }
                        }
                    }
            );
            Thread t2 = new Thread(
                    () -> {
                        for (int j = 0; j < c2.length; j++) {
                            synchronized (lock) {
                                while (ok) {
                                    try {
                                        lock.wait();
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                }
                                System.out.println(c2[j]);
                                ok = true;
                                lock.notifyAll();
                            }
                        }
                    }
            );
            t1.start();
            t2.start();
        }

        public static void PrintArrayTwo() {
            // 创建三个线程池，每个线程池负责打印一个数组
            ExecutorService executor1 = Executors.newSingleThreadExecutor(r -> new Thread(r, "数组c1打印线程"));
            ExecutorService executor2 = Executors.newSingleThreadExecutor(r -> new Thread(r, "数组c2打印线程"));
            ExecutorService executor3 = Executors.newSingleThreadExecutor(r -> new Thread(r, "数组c3打印线程"));

            try {
                // 创建三个CompletableFuture，分别负责打印三个数组
                CompletableFuture<Void> future1 = CompletableFuture.runAsync(() -> {
                    for (char c : c1) {
                        System.out.println("线程名称: " + Thread.currentThread().getName() + ", 字符: " + c);
                        try {
                            // 添加一点延迟，使输出更易于观察
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }, executor1);

                CompletableFuture<Void> future2 = CompletableFuture.runAsync(() -> {
                    for (char c : c2) {
                        System.out.println("线程名称: " + Thread.currentThread().getName() + ", 字符: " + c);
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }, executor2);

                CompletableFuture<Void> future3 = CompletableFuture.runAsync(() -> {
                    for (char c : c3) {
                        System.out.println("线程名称: " + Thread.currentThread().getName() + ", 字符: " + c);
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }, executor3);

                // 等待所有CompletableFuture完成
                CompletableFuture.allOf(future1, future2, future3).join();

            } finally {
                // 关闭线程池
                executor1.shutdown();
                executor2.shutdown();
                executor3.shutdown();
            }
        }
    }

}



