package refactor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class TreeMap<K extends Comparable<? super K>, V> implements StaticTreeMap<K, V> {
    private TreeMapNode<K, V> root;
    private int size;
    private V oldVal = null;

    /**
     * Getter method for root node.
     * @return root node
     */
    public TreeMapNode<K, V> getRoot() {
        return root;
    }

    @Override
    public V put(K key, V value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException();
        }
        oldVal = null;
        root = addH(root, key, value);
        return oldVal;
    }

    /**
     * Recursive helper method for add method.
     *
     * @param curr the root of the current subtree
     * @param key the key of the data to add to the tree
     * @param value the value of the data to add to the tree
     * @return the new root of the current subtree
     */
    private TreeMapNode<K, V> addH(TreeMapNode<K, V> curr, K key, V value) {
        if (curr == null) {
            size++;
            return new TreeMapNode<K, V>(key, value);
        }
        int comp = key.compareTo(curr.getKey());
        if (comp == 0) {
            oldVal = curr.getValue();
            curr.setValue(value);
            return curr;
        } else if (comp > 0) {
            curr.setRight(addH(curr.getRight(), key, value));
        } else {
            curr.setLeft(addH(curr.getLeft(), key, value));
        }

        update(curr);
        return balance(curr);
    }

    @Override
    public V remove(K key) {
        if (key == null) {
            throw new IllegalArgumentException();
        }

        TreeMapNode<K, V> dummy = new TreeMapNode<>(null, null);
        root = removeH(root, dummy, key);
        return dummy.getValue();
    }

    /**
     * Recursive helper method for remove method.
     *
     * @param curr the root of the current subtree
     * @param dummy extra node to store removed data
     * @param key the key to remove
     * @return the new root of the subtree
     */
    private TreeMapNode<K, V> removeH(TreeMapNode<K, V> curr, TreeMapNode<K, V> dummy, K key) {
        if (curr == null) {
            throw new NoSuchElementException();
        }
        int comp = key.compareTo(curr.getKey());
        if (comp > 0) {
            curr.setRight(removeH(curr.getRight(), dummy, key));
        } else if (comp < 0) {
            curr.setLeft(removeH(curr.getLeft(), dummy, key));
        } else {
            dummy.setValue(curr.getValue());
            --size;
            if (curr.getRight() == null) {
                return curr.getLeft();
            } else if (curr.getLeft() == null) {
                return curr.getRight();
            } else {
                TreeMapNode<K, V> predecessor = new TreeMapNode<K, V>(null, null);
                curr.setLeft(removePredecessor(curr.getLeft(), predecessor));
                curr.setValue(predecessor.getValue());
                curr.setKey(predecessor.getKey());
            }
        }

        update(curr);
        return balance(curr);
    }

    /**
     * Recursive helper method for removing the predecessor.
     *
     * @param curr the root of the current subtree
     * @param dummy extra node to store the predecessor
     * @return the new root of the subtree
     */
    private TreeMapNode<K, V> removePredecessor(TreeMapNode<K, V> curr, TreeMapNode<K, V> dummy) {
        if (curr.getRight() == null) {
            dummy.setValue(curr.getValue());
            dummy.setKey(curr.getKey());
            return curr.getLeft();
        } else {
            curr.setRight(removePredecessor(curr.getRight(), dummy));
            update(curr);
            return balance(curr);
        }
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException();
        }

        TreeMapNode<K, V> res = getH(root, key);
        if (res == null) {
            throw new NoSuchElementException();
        }

        return res.getValue();
    }

    /**
     * Recursive helper method for retrieving the data.
     *
     * @param curr the root of the current subtree
     * @param key the data to find in the tree
     * @return the data found in the tree
     */
    private TreeMapNode<K, V> getH(TreeMapNode<K, V> curr, K key) {
        if (curr == null) {
            return null;
        }
        int comp = key.compareTo(curr.getKey());
        if (comp > 0) {
            return getH(curr.getRight(), key);
        } else if (comp < 0) {
            return getH(curr.getLeft(), key);
        } else {
            return curr;
        }
    }

    @Override
    public List<V> getRange(K lower, K upper) {
        if (lower == null || upper == null) {
            throw new IllegalArgumentException("Range cannot be null");
        }
        ArrayList<V> t = new ArrayList<>();
        if (upper.compareTo(lower) < 0) {
            return t;
        }
        range(lower, upper, t, root);
        return t;
    }

    /**
     * Helper method to recursively add value in range to list.
     * @param lower lower bound of range
     * @param upper upper bound of range
     * @param t list to store values in range
     * @param cur current node
     */
    private void range(K lower, K upper, List<V> t, TreeMapNode<K, V> cur) {
        if (cur == null) {
            return;
        }
        int compLower = cur.getKey().compareTo(lower);
        if (compLower > 0) {
            range(lower, upper, t, cur.getLeft());
        }
        if (compLower >= 0) {
            int compUpper = cur.getKey().compareTo(upper);
            if (compUpper <= 0) {
                t.add(cur.getValue());
            }
            if (compUpper < 0) {
                range(lower, upper, t, cur.getRight());
            }
        } else {
            range(lower, upper, t, cur.getRight());
        }
    }

    @Override
    public boolean containsKey(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        return getH(root, key) != null;
    }

    @Override
    public Set<K> keySet() {
        HashSet<K> s = new HashSet<>();
        return pot(root, s);
    }

    /**
     * Helper method to find preorder traversal set of keys.
     *
     * @param cur current node
     * @param t set to store the preorder traversal
     * @return set of nodes of preorder traversal
     */
    private Set<K> pot(TreeMapNode<K, V> cur, Set<K> t) {
        if (cur != null) {
            t.add(cur.getKey());
            t = pot(cur.getLeft(), t);
            t = pot(cur.getRight(), t);
            return t;
        } else {
            return t;
        }
    }

    @Override
    public List<V> values() {
        ArrayList<V> t = new ArrayList<>();
        return iotValue(root, t);
    }

    /**
     * Helper method to find inorder traversal list of values.
     *
     * @param cur current node
     * @param t list to store the preorder traversal
     * @return list of nodes of preorder traversal
     */
    private List<V> iotValue(TreeMapNode<K, V> cur, List<V> t) {
        if (cur != null) {
            t = iotValue(cur.getLeft(), t);
            t.add(cur.getValue());
            t = iotValue(cur.getRight(), t);
            return t;
        } else {
            return t;
        }
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public int height() {
        return root == null ? -1 : root.getHeight();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Iterator<V> iterator() {
        return new TreeMapIterator();
    }

    /**
     * Updates a node's height and balance factor, assuming that the node's
     * children were both already properly updated.
     *
     * @param node the node to update (assume non-null)
     */
    private void update(TreeMapNode<K, V> node) {
        int leftH = -1;
        int rightH = -1;
        if (node.getLeft() != null) {
            leftH = node.getLeft().getHeight();
        }
        if (node.getRight() != null) {
            rightH = node.getRight().getHeight();
        }
        node.setHeight(Math.max(leftH, rightH) + 1);
        node.setBalanceFactor(leftH - rightH);
    }

    /**
     * @param node the root of the current subtree (assumed to be unbalanced)
     * @return the new root of the balanced subtree
     */
    private TreeMapNode<K, V> leftRotate(TreeMapNode<K, V> node) {
        TreeMapNode<K, V> newRoot = node.getRight();
        node.setRight(newRoot.getLeft());
        newRoot.setLeft(node);
        update(node);
        update(newRoot);
        return newRoot;
    }

    /**
     * @param node the root of the current subtree (assumed to be unbalanced)
     * @return the new root of the balanced subtree
     */
    private TreeMapNode<K, V> rightRotate(TreeMapNode<K, V> node) {
        TreeMapNode<K, V> newRoot = node.getLeft();
        node.setLeft(newRoot.getRight());
        newRoot.setRight(node);
        update(node);
        update(newRoot);
        return newRoot;
    }

    /**
     * Checks if the passed in node needs to be balanced and calls
     * the relevant rotation operations, if necessary.
     *
     * @param node the root of the current subtree
     * @return the new root of the balanced subtree
     */
    private TreeMapNode<K, V> balance(TreeMapNode<K, V> node) {
        int bf = node.getBalanceFactor();
        if (bf >= -1 && bf <= 1) { //balanced
            return node;
        } else if (bf > 1) { //BF = +2 left leaning
            if (node.getLeft().getBalanceFactor() >= 0) { //right rotate
                return rightRotate(node);
            } else { //left right rotate
                node.setLeft(leftRotate(node.getLeft()));
                return rightRotate(node);
            }
        } else { //BF = -2 right leaning
            if (node.getRight().getBalanceFactor() <= 0) { //left rotate
                return leftRotate(node);
            } else { //right left rotate
                node.setRight(rightRotate(node.getRight()));
                return leftRotate(node);
            }
        }
    }

    /**
     * Inner class that implements the iterator
     */
    private class TreeMapIterator implements Iterator<V> {
        private ArrayDeque<TreeMapNode<K, V>> t;

        /**
         * Constructor for iterator
         */
        public TreeMapIterator() {
            t = new ArrayDeque<>();
            addLeft(root);
        }

        /**
         * Adds everything in the left branch of current subtree
         * @param cur current node
         */
        private void addLeft(TreeMapNode<K, V> cur) {
            while (cur != null) {
                t.addFirst(cur);
                cur = cur.getLeft();
            }
        }

        /**
         * Checks if iterator has next element
         * @return whether iterator has next element
         */
        public boolean hasNext() {
            return !t.isEmpty();
        }

        /**
         * Iterates to next element in the hashMap
         * @return next key
         */
        public V next() {
            if (!hasNext()) {
                throw new NoSuchElementException("There is no next element");
            }
            TreeMapNode<K, V> cur = t.pop();
            if (cur.hasRight()) {
                addLeft(cur.getRight());
            }
            return cur.getValue();
        }
    }
}
