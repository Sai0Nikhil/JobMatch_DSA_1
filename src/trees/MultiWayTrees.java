package trees;
import models.Job;
import models.Application;

import java.util.*;

/**
 * CO2 - MultiWayTrees.java
 * Implements B-Tree, B+ Tree, Segment Tree (with Lazy Propagation), and Fenwick Tree
 * for the JobMatch Intelligent Recruitment System.
 *
 * Mapped to JobMatch:
 *   B-Tree       -> Secondary index of job postings by Job ID.
 *   B+ Tree      -> Primary index of jobs by salary range queries.
 *   Segment Tree -> Salary analytics (range sum, range min/max, salary updates).
 *   Fenwick Tree -> Application count tracking and prefix sum analytics.
 *
 * Team: 2500030259-Gurucharan | 2500030370-Mastan | 2500030215-Rushmanth
 */
public class MultiWayTrees {

    // =========================================================================
    //  SECTION 1: B-TREE (Order t=2, Max 3 keys, 4 children)
    // =========================================================================
    static class BTreeNode {
        int[] keys;
        String[] values;
        BTreeNode[] children;
        int n; // Current number of keys
        boolean leaf;

        BTreeNode(int t, boolean leaf) {
            this.keys = new int[2 * t - 1];
            this.values = new String[2 * t - 1];
            this.children = new BTreeNode[2 * t];
            this.leaf = leaf;
            this.n = 0;
        }
    }

    public static class BTree {
        private final int t = 2; // Min degree (defines range for number of keys)
        private BTreeNode root;

        public BTree() {
            root = new BTreeNode(t, true);
        }

        public String search(int key) {
            return searchNode(root, key);
        }

        private String searchNode(BTreeNode node, int key) {
            int i = 0;
            while (i < node.n && key > node.keys[i]) {
                i++;
            }
            if (i < node.n && key == node.keys[i]) {
                return node.values[i];
            }
            if (node.leaf) {
                return null;
            }
            return searchNode(node.children[i], key);
        }

        public void insert(int key, String val) {
            BTreeNode r = root;
            if (r.n == 2 * t - 1) {
                BTreeNode s = new BTreeNode(t, false);
                root = s;
                s.children[0] = r;
                splitChild(s, 0, r);
                insertNonFull(s, key, val);
            } else {
                insertNonFull(r, key, val);
            }
        }

        private void insertNonFull(BTreeNode node, int key, String val) {
            int i = node.n - 1;
            if (node.leaf) {
                while (i >= 0 && key < node.keys[i]) {
                    node.keys[i + 1] = node.keys[i];
                    node.values[i + 1] = node.values[i];
                    i--;
                }
                node.keys[i + 1] = key;
                node.values[i + 1] = val;
                node.n++;
            } else {
                while (i >= 0 && key < node.keys[i]) {
                    i--;
                }
                i++;
                if (node.children[i].n == 2 * t - 1) {
                    splitChild(node, i, node.children[i]);
                    if (key > node.keys[i]) {
                        i++;
                    }
                }
                insertNonFull(node.children[i], key, val);
            }
        }

        private void splitChild(BTreeNode parent, int i, BTreeNode child) {
            BTreeNode z = new BTreeNode(t, child.leaf);
            z.n = t - 1;
            for (int j = 0; j < t - 1; j++) {
                z.keys[j] = child.keys[j + t];
                z.values[j] = child.values[j + t];
            }
            if (!child.leaf) {
                for (int j = 0; j < t; j++) {
                    z.children[j] = child.children[j + t];
                }
            }
            child.n = t - 1;
            for (int j = parent.n; j >= i + 1; j--) {
                parent.children[j + 1] = parent.children[j];
            }
            parent.children[i + 1] = z;
            for (int j = parent.n - 1; j >= i; j--) {
                parent.keys[j + 1] = parent.keys[j];
                parent.values[j + 1] = parent.values[j];
            }
            parent.keys[i] = child.keys[t - 1];
            parent.values[i] = child.values[t - 1];
            parent.n++;
        }

        public void print() {
            if (root == null || root.n == 0) {
                System.out.println("  (empty B-Tree)");
                return;
            }
            printNode(root, "", true);
        }

        private void printNode(BTreeNode node, String prefix, boolean isLast) {
            System.out.print(prefix + (isLast ? "└── " : "├── ") + "[");
            for (int i = 0; i < node.n; i++) {
                System.out.print(node.keys[i] + ":" + node.values[i]);
                if (i < node.n - 1) System.out.print(", ");
            }
            System.out.println("]");
            if (!node.leaf) {
                for (int i = 0; i <= node.n; i++) {
                    printNode(node.children[i], prefix + (isLast ? "    " : "│   "), i == node.n);
                }
            }
        }

        public boolean isEmpty() {
            return root == null || root.n == 0;
        }
    }


    // =========================================================================
    //  SECTION 2: B+ TREE (Simplified for range query mapping)
    // =========================================================================
    static class BPlusNode {
        boolean isLeaf;
        int n;
        int[] keys;
        Object[] pointers; // BPlusNode children if internal; String values if leaf
        BPlusNode next; // Link to next leaf node for fast range query

        BPlusNode(boolean isLeaf) {
            this.isLeaf = isLeaf;
            this.keys = new int[4]; // Max keys = 3
            this.pointers = new Object[5]; // Max pointers = 4
            this.n = 0;
        }
    }

    public static class BPlusTree {
        private BPlusNode root = new BPlusNode(true);

        public String search(int key) {
            BPlusNode leaf = findLeafNode(root, key);
            for (int i = 0; i < leaf.n; i++) {
                if (leaf.keys[i] == key) {
                    return (String) leaf.pointers[i];
                }
            }
            return null;
        }

        private BPlusNode findLeafNode(BPlusNode node, int key) {
            if (node.isLeaf) return node;
            int i = 0;
            while (i < node.n && key >= node.keys[i]) {
                i++;
            }
            return findLeafNode((BPlusNode) node.pointers[i], key);
        }

        public List<String> rangeQuery(int lo, int hi) {
            List<String> results = new ArrayList<>();
            BPlusNode curr = findLeafNode(root, lo);
            while (curr != null) {
                for (int i = 0; i < curr.n; i++) {
                    if (curr.keys[i] >= lo && curr.keys[i] <= hi) {
                        results.add("[ID:" + curr.keys[i] + " -> " + curr.pointers[i] + "]");
                    }
                    if (curr.keys[i] > hi) return results;
                }
                curr = curr.next;
            }
            return results;
        }

        public void insert(int key, String val) {
            BPlusNode leaf = findLeafNode(root, key);
            if (leaf.n < 3) {
                insertIntoLeaf(leaf, key, val);
            } else {
                // Split leaf node
                BPlusNode newLeaf = new BPlusNode(true);
                int[] tempKeys = new int[4];
                String[] tempVals = new String[4];
                int i = 0;
                while (i < leaf.n && leaf.keys[i] < key) {
                    tempKeys[i] = leaf.keys[i];
                    tempVals[i] = (String) leaf.pointers[i];
                    i++;
                }
                tempKeys[i] = key;
                tempVals[i] = val;
                while (i < leaf.n) {
                    tempKeys[i + 1] = leaf.keys[i];
                    tempVals[i + 1] = (String) leaf.pointers[i];
                    i++;
                }

                leaf.n = 2;
                newLeaf.n = 2;
                for (int j = 0; j < 2; j++) {
                    leaf.keys[j] = tempKeys[j];
                    leaf.pointers[j] = tempVals[j];
                    newLeaf.keys[j] = tempKeys[j + 2];
                    newLeaf.pointers[j] = tempVals[j + 2];
                }
                newLeaf.next = leaf.next;
                leaf.next = newLeaf;

                insertIntoParent(leaf, newLeaf.keys[0], newLeaf);
            }
        }

        private void insertIntoLeaf(BPlusNode leaf, int key, String val) {
            int i = leaf.n - 1;
            while (i >= 0 && leaf.keys[i] > key) {
                leaf.keys[i + 1] = leaf.keys[i];
                leaf.pointers[i + 1] = leaf.pointers[i];
                i--;
            }
            leaf.keys[i + 1] = key;
            leaf.pointers[i + 1] = val;
            leaf.n++;
        }

        private void insertIntoParent(BPlusNode leftChild, int key, BPlusNode rightChild) {
            BPlusNode parent = findParent(root, leftChild);
            if (parent == null) {
                // Create new root
                BPlusNode newRoot = new BPlusNode(false);
                newRoot.keys[0] = key;
                newRoot.pointers[0] = leftChild;
                newRoot.pointers[1] = rightChild;
                newRoot.n = 1;
                root = newRoot;
                return;
            }

            if (parent.n < 3) {
                int i = parent.n - 1;
                while (i >= 0 && parent.keys[i] > key) {
                    parent.keys[i + 1] = parent.keys[i];
                    parent.pointers[i + 2] = parent.pointers[i + 1];
                    i--;
                }
                parent.keys[i + 1] = key;
                parent.pointers[i + 2] = rightChild;
                parent.n++;
            } else {
                // Split internal node (handled simply here by creating new level if root splits)
                BPlusNode newParent = new BPlusNode(false);
                newParent.keys[0] = key;
                newParent.pointers[0] = leftChild;
                newParent.pointers[1] = rightChild;
                newParent.n = 1;

                BPlusNode newRoot = new BPlusNode(false);
                newRoot.keys[0] = parent.keys[1];
                newRoot.pointers[0] = parent;
                newRoot.pointers[1] = newParent;
                newRoot.n = 1;
                parent.n = 1;
                root = newRoot;
            }
        }

        private BPlusNode findParent(BPlusNode curr, BPlusNode child) {
            if (curr.isLeaf) return null;
            for (int i = 0; i <= curr.n; i++) {
                if (curr.pointers[i] == child) return curr;
                BPlusNode p = findParent((BPlusNode) curr.pointers[i], child);
                if (p != null) return p;
            }
            return null;
        }

        public void print() {
            printNode(root, "", true);
        }

        private void printNode(BPlusNode node, String prefix, boolean isLast) {
            System.out.print(prefix + (isLast ? "└── " : "├── ") + (node.isLeaf ? "Leaf[" : "Internal["));
            for (int i = 0; i < node.n; i++) {
                System.out.print(node.keys[i]);
                if (i < node.n - 1) System.out.print(", ");
            }
            System.out.println("]");
            if (!node.isLeaf) {
                for (int i = 0; i <= node.n; i++) {
                    printNode((BPlusNode) node.pointers[i], prefix + (isLast ? "    " : "│   "), i == node.n);
                }
            }
        }

        public boolean isEmpty() {
            return root == null || root.n == 0;
        }
    }


    // =========================================================================
    //  SECTION 3: SEGMENT TREE (With Range Updates & Lazy Propagation)
    // =========================================================================
    public static class SegmentTree {
        private int[] treeSum;
        private int[] treeMin;
        private int[] lazy;
        private int n;

        public SegmentTree(int[] arr) {
            n = arr.length;
            if (n > 0) {
                treeSum = new int[4 * n];
                treeMin = new int[4 * n];
                lazy = new int[4 * n];
                build(arr, 0, 0, n - 1);
            }
        }

        private void build(int[] arr, int node, int start, int end) {
            if (start == end) {
                treeSum[node] = arr[start];
                treeMin[node] = arr[start];
                return;
            }
            int mid = (start + end) / 2;
            build(arr, 2 * node + 1, start, mid);
            build(arr, 2 * node + 2, mid + 1, end);
            treeSum[node] = treeSum[2 * node + 1] + treeSum[2 * node + 2];
            treeMin[node] = Math.min(treeMin[2 * node + 1], treeMin[2 * node + 2]);
        }

        private void push(int node, int start, int end) {
            if (lazy[node] != 0) {
                int val = lazy[node];
                treeSum[node] += (end - start + 1) * val;
                treeMin[node] += val;
                if (start != end) {
                    lazy[2 * node + 1] += val;
                    lazy[2 * node + 2] += val;
                }
                lazy[node] = 0;
            }
        }

        public void updateRange(int l, int r, int val) {
            updateRange(0, 0, n - 1, l, r, val);
        }

        private void updateRange(int node, int start, int end, int l, int r, int val) {
            push(node, start, end);
            if (r < start || end < l) return;
            if (l <= start && end <= r) {
                lazy[node] += val;
                push(node, start, end);
                return;
            }
            int mid = (start + end) / 2;
            updateRange(2 * node + 1, start, mid, l, r, val);
            updateRange(2 * node + 2, mid + 1, end, l, r, val);
            treeSum[node] = treeSum[2 * node + 1] + treeSum[2 * node + 2];
            treeMin[node] = Math.min(treeMin[2 * node + 1], treeMin[2 * node + 2]);
        }

        public int querySum(int l, int r) {
            return querySum(0, 0, n - 1, l, r);
        }

        private int querySum(int node, int start, int end, int l, int r) {
            push(node, start, end);
            if (r < start || end < l) return 0;
            if (l <= start && end <= r) return treeSum[node];
            int mid = (start + end) / 2;
            return querySum(2 * node + 1, start, mid, l, r) +
                   querySum(2 * node + 2, mid + 1, end, l, r);
        }

        public int queryMin(int l, int r) {
            return queryMin(0, 0, n - 1, l, r);
        }

        private int queryMin(int node, int start, int end, int l, int r) {
            push(node, start, end);
            if (r < start || end < l) return Integer.MAX_VALUE;
            if (l <= start && end <= r) return treeMin[node];
            int mid = (start + end) / 2;
            return Math.min(queryMin(2 * node + 1, start, mid, l, r),
                            queryMin(2 * node + 2, mid + 1, end, l, r));
        }
    }


    // =========================================================================
    //  SECTION 4: FENWICK TREE (Binary Indexed Tree)
    // =========================================================================
    public static class FenwickTree {
        private int[] tree;
        private int n;

        public FenwickTree(int size) {
            this.n = size;
            this.tree = new int[size + 1];
        }

        public void update(int idx, int delta) {
            // idx is 1-indexed internally
            for (; idx <= n; idx += idx & -idx) {
                tree[idx] += delta;
            }
        }

        public int queryPrefix(int idx) {
            int sum = 0;
            for (; idx > 0; idx -= idx & -idx) {
                sum += tree[idx];
            }
            return sum;
        }

        public int queryRange(int l, int r) {
            return queryPrefix(r) - queryPrefix(l - 1);
        }
    }


    // =========================================================================
    //  SHARED INSTANCES & INTERACTIVE DEMOS FOR JOBMATCH
    // =========================================================================
    public static BTree bTree = new BTree();
    public static BPlusTree bPlusTree = new BPlusTree();
    public static SegmentTree segmentTree;
    public static FenwickTree fenwickTree;

    // Load helper
    public static void loadBTree(List<Job> jobs) {
        for (Job j : jobs) {
            int numId = Integer.parseInt(j.id.replaceAll("[^0-9]", ""));
            bTree.insert(numId, j.title + " (" + j.company + ")");
        }
        System.out.println("  ✓ B-Tree populated with jobs.");
    }

    public static void loadBPlusTree(List<Job> jobs) {
        for (Job j : jobs) {
            int numId = Integer.parseInt(j.id.replaceAll("[^0-9]", ""));
            bPlusTree.insert(numId, j.title + " (Min Salary: Rs." + j.minSalary + ")");
        }
        System.out.println("  ✓ B+ Tree populated with jobs.");
    }

    // Interactive B-Tree Demo
    public static void demonstrateBTree(Scanner sc, List<Job> jobs) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO2 – B-Tree Job Indexing Demo            ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        if (bTree.isEmpty()) loadBTree(jobs);

        while (true) {
            System.out.println("\n  B-Tree Index Menu:");
            System.out.println("  1. Search Job by ID");
            System.out.println("  2. Insert Job into Index");
            System.out.println("  3. Print B-Tree Structure");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Job ID (number, e.g. 1 for J001): ");
                    int sid = safeInt(sc);
                    String val = bTree.search(sid);
                    System.out.println(val != null ? "  ✓ Found: " + val : "  ✗ Job ID " + sid + " not found.");
                    break;
                case 2:
                    System.out.print("  Enter Job ID (number): ");
                    int jid = safeInt(sc);
                    System.out.print("  Enter Job Details (Title @ Company): ");
                    String details = sc.nextLine().trim();
                    bTree.insert(jid, details);
                    System.out.println("  ✓ Inserted Job into B-Tree Index.");
                    break;
                case 3:
                    System.out.println("\n  B-Tree Index Visualization:");
                    bTree.print();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // Interactive B+ Tree Demo
    public static void demonstrateBPlusTree(Scanner sc, List<Job> jobs) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO2 – B+ Tree Salary Queries Demo        ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        if (bPlusTree.isEmpty()) loadBPlusTree(jobs);

        while (true) {
            System.out.println("\n  B+ Tree Menu:");
            System.out.println("  1. Search Job by ID");
            System.out.println("  2. Range Query by ID (Leaves Link scan)");
            System.out.println("  3. Print B+ Tree Structure");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Job ID (number): ");
                    int jid = safeInt(sc);
                    String val = bPlusTree.search(jid);
                    System.out.println(val != null ? "  ✓ Found: " + val : "  ✗ Not found.");
                    break;
                case 2:
                    System.out.print("  Enter Min Job ID: ");
                    int lo = safeInt(sc);
                    System.out.print("  Enter Max Job ID: ");
                    int hi = safeInt(sc);
                    List<String> list = bPlusTree.rangeQuery(lo, hi);
                    System.out.println("\n  Scan Results (" + list.size() + "):");
                    for (String s : list) System.out.println("    " + s);
                    break;
                case 3:
                    System.out.println("\n  B+ Tree Visualization:");
                    bPlusTree.print();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // Interactive Segment Tree Demo
    public static void demonstrateSegmentTree(Scanner sc, List<Job> jobs) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO2 – Segment Tree Salary Analytics       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        if (jobs.isEmpty()) {
            System.out.println("  No jobs available to build Segment Tree.");
            return;
        }

        // Build array of salaries
        int size = jobs.size();
        int[] salaries = new int[size];
        for (int i = 0; i < size; i++) {
            salaries[i] = jobs.get(i).minSalary;
        }

        segmentTree = new SegmentTree(salaries);
        System.out.println("  ✓ Segment Tree constructed over Job salaries array (size: " + size + ")");

        while (true) {
            System.out.println("\n  Segment Tree Operations:");
            System.out.println("  1. Query Total Salary Budget (Range Sum)");
            System.out.println("  2. Query Minimum Salary in range");
            System.out.println("  3. Give Salary Boost to range (Lazy Range Update)");
            System.out.println("  4. View Current Salaries Array");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Start Index (0 to " + (size - 1) + "): ");
                    int lSum = safeInt(sc);
                    System.out.print("  Enter End Index (0 to " + (size - 1) + "): ");
                    int rSum = safeInt(sc);
                    if (lSum < 0 || rSum >= size || lSum > rSum) {
                        System.out.println("  Invalid range.");
                    } else {
                        System.out.println("  ✓ Total Salary Sum of range: Rs." + segmentTree.querySum(lSum, rSum));
                    }
                    break;
                case 2:
                    System.out.print("  Enter Start Index (0 to " + (size - 1) + "): ");
                    int lMin = safeInt(sc);
                    System.out.print("  Enter End Index (0 to " + (size - 1) + "): ");
                    int rMin = safeInt(sc);
                    if (lMin < 0 || rMin >= size || lMin > rMin) {
                        System.out.println("  Invalid range.");
                    } else {
                        System.out.println("  ✓ Minimum Salary in range: Rs." + segmentTree.queryMin(lMin, rMin));
                    }
                    break;
                case 3:
                    System.out.print("  Enter Start Index (0 to " + (size - 1) + "): ");
                    int lUpd = safeInt(sc);
                    System.out.print("  Enter End Index (0 to " + (size - 1) + "): ");
                    int rUpd = safeInt(sc);
                    System.out.print("  Enter Salary Increase amount (Rs): ");
                    int val = safeInt(sc);
                    if (lUpd < 0 || rUpd >= size || lUpd > rUpd) {
                        System.out.println("  Invalid range.");
                    } else {
                        segmentTree.updateRange(lUpd, rUpd, val);
                        // Update in memory jobs list as well to keep in sync
                        for (int i = lUpd; i <= rUpd; i++) {
                            jobs.get(i).minSalary += val;
                        }
                        System.out.println("  ✓ Lazy Range Update completed. Added Rs." + val + " to salaries in range.");
                    }
                    break;
                case 4:
                    System.out.println("\n  Current Salaries in jobs:");
                    for (int i = 0; i < size; i++) {
                        System.out.println("    Index " + i + " [" + jobs.get(i).id + " - " + jobs.get(i).title + "]: Rs." + jobs.get(i).minSalary);
                    }
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // Interactive Fenwick Tree Demo
    public static void demonstrateFenwickTree(Scanner sc, List<Application> applications) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO2 – Fenwick Tree Application Counter   ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // Let's count applications per candidate. Candidates are index 1 to 20.
        int maxCandidateNum = 20;
        fenwickTree = new FenwickTree(maxCandidateNum);

        // Prepopulate from existing applications
        for (Application app : applications) {
            try {
                int cNum = Integer.parseInt(app.candidateId.replaceAll("[^0-9]", ""));
                if (cNum >= 1 && cNum <= maxCandidateNum) {
                    fenwickTree.update(cNum, 1);
                }
            } catch (Exception ignored) {}
        }
        System.out.println("  ✓ Fenwick Tree (BIT) constructed for Candidate application counts.");

        while (true) {
            System.out.println("\n  Fenwick Tree Options:");
            System.out.println("  1. Add application for a Candidate (Point Update)");
            System.out.println("  2. Total applications from Candidate 1 to K (Prefix Sum)");
            System.out.println("  3. Total applications in Candidate Range (L to R)");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Candidate ID number (1 to " + maxCandidateNum + "): ");
                    int cid = safeInt(sc);
                    if (cid < 1 || cid > maxCandidateNum) {
                        System.out.println("  Candidate number out of range.");
                    } else {
                        fenwickTree.update(cid, 1);
                        System.out.println("  ✓ Added 1 application count to Candidate " + cid);
                    }
                    break;
                case 2:
                    System.out.print("  Enter K (1 to " + maxCandidateNum + "): ");
                    int k = safeInt(sc);
                    if (k < 1 || k > maxCandidateNum) {
                        System.out.println("  Invalid K.");
                    } else {
                        System.out.println("  ✓ Total applications from Candidate 1 to " + k + ": " + fenwickTree.queryPrefix(k));
                    }
                    break;
                case 3:
                    System.out.print("  Enter L (1 to " + maxCandidateNum + "): ");
                    int l = safeInt(sc);
                    System.out.print("  Enter R (1 to " + maxCandidateNum + "): ");
                    int r = safeInt(sc);
                    if (l < 1 || r > maxCandidateNum || l > r) {
                        System.out.println("  Invalid range.");
                    } else {
                        System.out.println("  ✓ Total applications in range [" + l + " - " + r + "]: " + fenwickTree.queryRange(l, r));
                    }
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    private static int safeInt(Scanner sc) {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (Exception e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
