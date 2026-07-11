package refactor;

public class TreeMapNode<K, V> {
    private K key;
    private V value;
    private TreeMapNode<K, V> left;
    private TreeMapNode<K, V> right;
    private int height;
    private int balanceFactor;

    /**
     * Create a Tree Map node with the specified value.
     *
     * @param key the key to be stored in this node
     * @param value the value to be stored in this node
     */
    public TreeMapNode(K key, V value) {
        this.key = key;
        this.value = value;
    }

    /**
     * Get the value in this node.
     *
     * @return value in this node
     */
    public V getValue() {
        return value;
    }

    /**
     * Set the value in this node.
     *
     * @param value value to store in this node
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Get the key in this node.
     *
     * @return key in this node
     */
    public K getKey() {
        return key;
    }

    /**
     * Set the value in this node.
     *
     * @param key value to store in this node
     */
    public void setKey(K key) {
        this.key = key;
    }

    /**
     * Get the node to the left of this node.
     *
     * @return node to the left of this node.
     */
    public TreeMapNode<K, V> getLeft() {
        return left;
    }

    /**
     * Set the node to the left of this node.
     *
     * @param left node to the left of this node
     */
    public void setLeft(TreeMapNode<K, V> left) {
        this.left = left;
    }

    /**
     * Returns if the current node has a left child.
     * @return if current node has left child
     */
    public boolean hasLeft() {
        return this.left != null;
    }

    /**
     * Returns if the current node has a right child.
     * @return if current node has right child
     */
    public boolean hasRight() {
        return this.right != null;
    }

    /**
     * Get the node to the right of this node.
     *
     * @return node to the right of this node.
     */
    public TreeMapNode<K, V> getRight() {
        return right;
    }

    /**
     * Set the node to the right of this node.
     *
     * @param right node to the right of this node
     */
    public void setRight(TreeMapNode<K, V> right) {
        this.right = right;
    }

    /**
     * Get the height of this node.
     *
     * @return height of this node
     */
    public int getHeight() {
        return height;
    }

    /**
     * Set the height of this node.
     *
     * @param height height of this node
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * Get the balance factor of this node.
     *
     * @return balance factor of this node.
     */
    public int getBalanceFactor() {
        return balanceFactor;
    }

    /**
     * Set the balance factor of this node.
     *
     * @param balanceFactor balance factor of this node
     */
    public void setBalanceFactor(int balanceFactor) {
        this.balanceFactor = balanceFactor;
    }

    @Override
    public String toString() {
        return String.format("Node containing %s (height %d, bf %d)",
                value.toString(), height, balanceFactor);
    }
}
