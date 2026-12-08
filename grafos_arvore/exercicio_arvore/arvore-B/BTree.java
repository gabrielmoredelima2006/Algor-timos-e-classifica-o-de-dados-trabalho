import java.util.ArrayList;
import java.util.List;

public class BTree {
    static class Node {
        int n;
        int[] keys;
        Node[] children;
        boolean leaf;

        Node(int t, boolean leaf) {
            this.leaf = leaf;
            this.keys = new int[2 * t - 1];
            this.children = new Node[2 * t];
            this.n = 0;
        }
    }

    final int t;
    Node root;

    public BTree(int t) {
        if (t < 2) throw new IllegalArgumentException("t deve ser >= 2");
        this.t = t;
        this.root = new Node(t, true);
    }

    public boolean contains(int k) {
        Node x = root;
        while (x != null) {
            int i = 0;
            while (i < x.n && k > x.keys[i]) i++;
            if (i < x.n && k == x.keys[i]) return true;
            if (x.leaf) return false;
            x = x.children[i];
        }
        return false;
    }

    public boolean insert(int k) {
        if (contains(k)) return false;
        Node r = root;
        if (r.n == 2 * t - 1) {
            Node s = new Node(t, false);
            s.children[0] = r;
            root = s;
            splitChild(s, 0);
            insertNonFull(s, k);
        } else {
            insertNonFull(r, k);
        }
        return true;
    }

    private void splitChild(Node x, int i) {
        Node y = x.children[i];
        Node z = new Node(t, y.leaf);
        z.n = t - 1;
        for (int j = 0; j < t - 1; j++) z.keys[j] = y.keys[j + t];
        if (!y.leaf) for (int j = 0; j < t; j++) z.children[j] = y.children[j + t];
        y.n = t - 1;
        for (int j = x.n; j >= i + 1; j--) x.children[j + 1] = x.children[j];
        x.children[i + 1] = z;
        for (int j = x.n - 1; j >= i; j--) x.keys[j + 1] = x.keys[j];
        x.keys[i] = y.keys[t - 1];
        x.n++;
    }

    private void insertNonFull(Node x, int k) {
        int i = x.n - 1;
        if (x.leaf) {
            while (i >= 0 && k < x.keys[i]) {
                x.keys[i + 1] = x.keys[i];
                i--;
            }
            x.keys[i + 1] = k;
            x.n++;
        } else {
            while (i >= 0 && k < x.keys[i]) i--;
            i++;
            if (x.children[i].n == 2 * t - 1) {
                splitChild(x, i);
                if (k > x.keys[i]) i++;
            }
            insertNonFull(x.children[i], k);
        }
    }

    public boolean remove(int k) {
        if (!contains(k)) return false;
        remove(root, k);
        if (root.n == 0 && !root.leaf) root = root.children[0];
        return true;
    }

    private void remove(Node x, int k) {
        int idx = 0;
        while (idx < x.n && x.keys[idx] < k) idx++;

        if (idx < x.n && x.keys[idx] == k) {
            if (x.leaf) {
                for (int i = idx + 1; i < x.n; i++) x.keys[i - 1] = x.keys[i];
                x.n--;
            } else {
                removeFromInternal(x, idx);
            }
        } else {
            boolean last = (idx == x.n);
            if (x.children[idx].n < t) fill(x, idx);
            if (last && idx > x.n) remove(x.children[idx - 1], k);
            else remove(x.children[idx], k);
        }
    }

    private void removeFromInternal(Node x, int idx) {
        int k = x.keys[idx];
        if (x.children[idx].n >= t) {
            int pred = maxKey(x.children[idx]);
            x.keys[idx] = pred;
            remove(x.children[idx], pred);
        } else if (x.children[idx + 1].n >= t) {
            int succ = minKey(x.children[idx + 1]);
            x.keys[idx] = succ;
            remove(x.children[idx + 1], succ);
        } else {
            merge(x, idx);
            remove(x.children[idx], k);
        }
    }

    private int maxKey(Node x) {
        while (!x.leaf) x = x.children[x.n];
        return x.keys[x.n - 1];
    }

    private int minKey(Node x) {
        while (!x.leaf) x = x.children[0];
        return x.keys[0];
    }

    private void fill(Node x, int idx) {
        if (idx != 0 && x.children[idx - 1].n >= t) borrowFromPrev(x, idx);
        else if (idx != x.n && x.children[idx + 1].n >= t) borrowFromNext(x, idx);
        else if (idx != x.n) merge(x, idx);
        else merge(x, idx - 1);
    }

    private void borrowFromPrev(Node x, int idx) {
        Node c = x.children[idx], s = x.children[idx - 1];
        for (int i = c.n - 1; i >= 0; i--) c.keys[i + 1] = c.keys[i];
        if (!c.leaf) for (int i = c.n; i >= 0; i--) c.children[i + 1] = c.children[i];
        c.keys[0] = x.keys[idx - 1];
        if (!c.leaf) c.children[0] = s.children[s.n];
        x.keys[idx - 1] = s.keys[s.n - 1];
        c.n++;
        s.n--;
    }

    private void borrowFromNext(Node x, int idx) {
        Node c = x.children[idx], s = x.children[idx + 1];
        c.keys[c.n] = x.keys[idx];
        if (!c.leaf) c.children[c.n + 1] = s.children[0];
        x.keys[idx] = s.keys[0];
        for (int i = 1; i < s.n; i++) s.keys[i - 1] = s.keys[i];
        if (!s.leaf) for (int i = 1; i <= s.n; i++) s.children[i - 1] = s.children[i];
        c.n++;
        s.n--;
    }

    private void merge(Node x, int idx) {
        Node c = x.children[idx], s = x.children[idx + 1];
        c.keys[t - 1] = x.keys[idx];
        for (int i = 0; i < s.n; i++) c.keys[i + t] = s.keys[i];
        if (!c.leaf) for (int i = 0; i <= s.n; i++) c.children[i + t] = s.children[i];
        for (int i = idx + 1; i < x.n; i++) x.keys[i - 1] = x.keys[i];
        for (int i = idx + 2; i <= x.n; i++) x.children[i - 1] = x.children[i];
        c.n += s.n + 1;
        x.n--;
    }

    public void rangeQuery(int min, int max) {
        List<Integer> r = rangeList(min, max);
        System.out.println("[" + min + ", " + max + "] -> " + r);
    }

    public List<Integer> rangeList(int min, int max) {
        List<Integer> out = new ArrayList<>();
        if (min <= max) range(root, min, max, out);
        return out;
    }

    private void range(Node x, int min, int max, List<Integer> out) {
        int i = 0;
        while (i < x.n && x.keys[i] < min) i++;
        while (i < x.n && x.keys[i] <= max) {
            if (!x.leaf) range(x.children[i], min, max, out);
            out.add(x.keys[i]);
            i++;
        }
        if (!x.leaf) range(x.children[i], min, max, out);
    }

    public int count(int min, int max) {
        if (min > max) return 0;
        return count(root, min, max);
    }

    private int count(Node x, int min, int max) {
        int total = 0;
        int i = 0;
        while (i < x.n && x.keys[i] < min) i++;
        while (i < x.n && x.keys[i] <= max) {
            if (!x.leaf) total += count(x.children[i], min, max);
            total++;
            i++;
        }
        if (!x.leaf) total += count(x.children[i], min, max);
        return total;
    }

    public boolean isEmpty() {
        return root.n == 0;
    }

    public void checkInvariants() {
        int[] leafDepth = {-1};
        check(root, true, Integer.MIN_VALUE, Integer.MAX_VALUE, 0, leafDepth);
    }

    private void check(Node x, boolean isRoot, long lo, long hi, int depth, int[] leafDepth) {
        if (x.n > 2 * t - 1) throw new IllegalStateException("nó com chaves demais");
        if (!isRoot && x.n < t - 1) throw new IllegalStateException("nó com chaves de menos");
        for (int i = 0; i < x.n; i++) {
            if (x.keys[i] <= lo || x.keys[i] >= hi) throw new IllegalStateException("chave fora do limite");
            if (i > 0 && x.keys[i - 1] >= x.keys[i]) throw new IllegalStateException("chaves fora de ordem");
        }
        if (x.leaf) {
            if (leafDepth[0] == -1) leafDepth[0] = depth;
            else if (leafDepth[0] != depth) throw new IllegalStateException("folhas em profundidades diferentes");
        } else {
            for (int i = 0; i <= x.n; i++) {
                long l = (i == 0) ? lo : x.keys[i - 1];
                long h = (i == x.n) ? hi : x.keys[i];
                check(x.children[i], false, l, h, depth + 1, leafDepth);
            }
        }
    }
}
