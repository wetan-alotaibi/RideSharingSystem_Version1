package pkg212_project2;

public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    private BSTNode<K, T> root, current;
    private int size;                       // number of keys, kept by insert and removeKey

    // Builds an empty tree.
    public BST() {
        root = current = null;
        size = 0;
    }

    // Returns true if the tree has no keys.
    public boolean empty() {
        return root == null;
    }

    // Returns the number of keys: the field, so no walk is needed (O(1)).
    public int size() {
        return size;
    }

    // Returns the data of the current node.
    public T retrieve() {
        return current.data;
    }

    // Searches for the key on one path down. Found: current is on its node.
    // Not found: current is on the last node visited (the parent the key would get).
    public boolean findKey(K tkey) {
        BSTNode<K, T> p = root, q = root;
        if (empty())
            return false;
        while (p != null) {
            q = p;
            if (tkey.compareTo(p.key) == 0) {          // p.key == tkey
                current = p;
                return true;
            } else if (tkey.compareTo(p.key) < 0)       // tkey < p.key
                p = p.left;
            else
                p = p.right;
        }
        current = q;                                    // the last node visited
        return false;
    }

    // Inserts the key with its data as a new leaf; current goes to the new node.
    public boolean insert(K k, T val) {
        BSTNode<K, T> p, q = current;
        // rule: keys are unique: a key already in is refused and current does not change
        if (findKey(k)) {
            current = q;                                // findKey moved it
            return false;                               // key already in
        }
        p = new BSTNode<K, T>(k, val);
        size++;                                         // one more key
        if (empty()) {
            root = current = p;
            return true;
        } else {
            // current is the parent of the new key
            if (k.compareTo(current.key) < 0)           // k < current.key
                current.left = p;
            else
                current.right = p;
            current = p;
            return true;
        }
    }

    // Removes the key and its data; current goes to the root.
    public boolean removeKey(K key) {
        BooleanWrapper removed = new BooleanWrapper(false);
        BSTNode<K, T> p;
        p = remove_aux(key, root, removed);
        current = root = p;
        // rule: a key that is not in the tree is not removed, and size counts it once
        if (removed.get())
            size--;
        return removed.get();
    }

    // Removes the key from the subtree p and returns the new subtree; flag becomes true if found.
    private BSTNode<K, T> remove_aux(K key, BSTNode<K, T> p, BooleanWrapper flag) {
        BSTNode<K, T> q, child = null;
        if (p == null)
            return null;
        if (key.compareTo(p.key) < 0)                   // key < p.key
            p.left = remove_aux(key, p.left, flag);     // go left
        else if (key.compareTo(p.key) > 0)              // key > p.key
            p.right = remove_aux(key, p.right, flag);   // go right
        else {                                          // key is found
            flag.set(true);
            // rule: two children: the smallest key of the right subtree takes the node's place
            if (p.left != null && p.right != null) {
                q = find_min(p.right);
                p.key = q.key;
                p.data = q.data;
                p.right = remove_aux(q.key, p.right, flag);   // that node is case 1 or 2
            } else {
                // rule: no child or one child: the child (or null) takes the node's place
                if (p.right == null)                    // one child
                    child = p.left;
                else if (p.left == null)                // one child
                    child = p.right;
                return child;
            }
        }
        return p;
    }

    // Returns the node with the smallest key of the subtree p: its leftmost node.
    private BSTNode<K, T> find_min(BSTNode<K, T> p) {
        while (p.left != null)
            p = p.left;
        return p;
    }

    // Returns the data of all nodes in increasing order of key.
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        recInOrder(root, result);
        return result;
    }

    // Adds the data of the subtree p to the end of result: left, node, right.
    private void recInOrder(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null)
            return;
        recInOrder(p.left, result);
        result.insert(p.data);                          // insert on a new list = add at the end
        recInOrder(p.right, result);
    }

    // Returns, in increasing order of key, the data of every node with low <= key <= high.
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        recRange(root, low, high, result);
        return result;
    }

    // Adds the data of the nodes of p in the range, visiting only the sides that can hold some
    // (intervalSearch in the slides).
    private void recRange(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null)
            return;
        // rule: go left only if smaller keys can still be >= low
        if (low.compareTo(p.key) < 0)
            recRange(p.left, low, high, result);
        if (low.compareTo(p.key) <= 0 && p.key.compareTo(high) <= 0)
            result.insert(p.data);
        // rule: go right only if larger keys can still be <= high
        if (p.key.compareTo(high) < 0)
            recRange(p.right, low, high, result);
    }

    // Returns the number of nodes on the longest root-to-leaf path (0 if empty).
    public int height() {
        return recHeight(root);
    }

    // Returns the height of the subtree p: the taller side + 1 for p.
    private int recHeight(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        int leftH = recHeight(p.left);
        int rightH = recHeight(p.right);
        return leftH > rightH ? leftH + 1 : rightH + 1;
    }

    // Returns the number of nodes a search for the key visits; the tree and current do not change.
    public int nbKeyComp(K key) {
        BSTNode<K, T> p = root;                         // p walks, current stays where it is
        int count = 0;
        while (p != null) {
            count++;                                    // one comparison with this node
            if (key.compareTo(p.key) == 0)
                return count;
            else if (key.compareTo(p.key) < 0)
                p = p.left;
            else
                p = p.right;
        }
        return count;
    }
}

    

