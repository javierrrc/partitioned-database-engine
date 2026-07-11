package implement;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * A linear-probing HashMap implementation. Implements {@link Iterable}.
 */
public class HashMap<K, V> implements Iterable<K> {

    /**
     * The initial capacity of the LinearProbingHashMap when created with the
     * default constructor.
     */
    public static final int INITIAL_CAPACITY = 13;

    /**
     * The max load factor of the LinearProbingHashMap.
     */
    public static final double MAX_LOAD_FACTOR = 0.67;

    private MapEntry<K, V>[] table;
    private int size;

    /**
     * Constructs a new Linear Probing HashMap with an initial capacity of
     * {@code INITIAL_CAPACITY}.
     */
    @SuppressWarnings("unchecked") //suppresses warnings for casting table
    public HashMap() {
        table = (MapEntry<K, V>[]) new MapEntry[INITIAL_CAPACITY];
        size = 0;
    }

    /**
     * Constructs a new LinearProbingHashMap with the given initial capacity.
     *
     * @param initialCapacity the initial capacity of the backing array; assumed positive
     */
    @SuppressWarnings("unchecked")
    public HashMap(int initialCapacity) {
        table = (MapEntry<K, V>[]) new MapEntry[initialCapacity];
        size = 0;
    }

    /**
     * Adds the given key-value pair to the map. If an entry in the map
     * already has this key, replace the entry's value with the new one
     * passed in.
     *
     * Collisions are resolved via linear probing.
     *
     * If a value was updated, return the old value; otherwise, return null.
     *
     * @param key   the key to add
     * @param value the value to add
     * @return null if the key was not already in the map. If it was in the
     * map, return the old value associated with it
     * @throws IllegalArgumentException if key or value is null
     */
    public V put(K key, V value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException("Key and value cannot be null");
        }
        int index = Math.abs(key.hashCode() % table.length);
        boolean hasPrevIndex = false;
        int minIndex = table.length + 1;
        MapEntry<K, V> newEntry = new MapEntry<>(key, value, false);
        for (int i = 0; i < table.length; i++) {
            int cur = (index + i) % table.length;
            if (table[cur] == null) { //empty index
                if (!hasPrevIndex) { //if no smaller available index
                    table[cur] = newEntry; //set current index to new entry
                    size++;
                    loadCheck();
                    return null;
                } else { //set smallest available index to new entry
                    table[(index + minIndex) % table.length] = newEntry;
                    size++;
                    loadCheck();
                    return null;
                }
            } else if (table[cur].getKey().equals(key)) { //found key in backing array
                if (table[cur].isRemoved()) { //it is a del marker for key
                    if (!hasPrevIndex) { //if there isn't a smaller available index to put entry
                        table[cur] = newEntry;
                    } else { //put entry in smallest available index
                        table[(index + minIndex) % table.length] = newEntry;
                    }
                    size++;
                    loadCheck();
                    return null; //return null because no values were replaced
                } else {
                    V data = table[cur].getValue(); //key already exists in array (not removed)
                    table[cur] = newEntry; //replace value
                    loadCheck();
                    return data; //return old value
                }
            } else if (table[cur].isRemoved()) { //if del marker found
                minIndex = Math.min(i, minIndex); //keep track of smallest index found del marker
                hasPrevIndex = true; //found available index
            }
        }
        if (hasPrevIndex) {
            table[(index + minIndex) % table.length] = newEntry;
            size++;
            loadCheck();
            return null;
        }
        loadCheck();
        return null;
    }

    /**
     * Helper method to check if table exceeds max load factor, resizes if necessary
     */
    private void loadCheck() {
        if ((double) size / table.length > MAX_LOAD_FACTOR) {
            resizeBackingTable(2 * table.length + 1);
        }
    }

    /**
     * Removes the entry with a matching key from map by marking the entry as
     * removed.
     *
     * @param key the key to remove
     * @return the value previously associated with the key
     * @throws IllegalArgumentException if key is null
     * @throws NoSuchElementException   if the key is not in the map
     */
    public V remove(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        int index = Math.abs(key.hashCode() % table.length);
        for (int i = 0; i < table.length; i++) {
            int cur = (index + i) % table.length;
            if (table[cur] == null) {
                break;
            }
            if (table[cur].getKey().equals(key) && !table[cur].isRemoved()) {
                table[cur].setRemoved(true);
                size--;
                return table[cur].getValue();
            }
        }
        throw new NoSuchElementException("Key is not in the map");
    }

    /**
     * Gets the value associated with the given key.
     *
     * @param key the key to search for in the map
     * @return the value associated with the given key
     * @throws IllegalArgumentException if key is null
     * @throws NoSuchElementException   if the key is not in the map
     */
    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        int index = Math.abs(key.hashCode() % table.length);
        for (int i = 0; i < table.length; i++) {
            int cur = (index + i) % table.length;
            if (table[cur] == null) {
                break;
            }
            if (table[cur].getKey().equals(key) && !table[cur].isRemoved()) {
                return table[cur].getValue();
            }
        }
        throw new NoSuchElementException("Key is not in the map");
    }

    /**
     * Gets the value associated with the given key, or returns a provided default value.
     * 
     * @param key the key to search for in the map
     * @param defaultValue the value to return if key not found
     * @return the value associated with the given key if found,
     * {@code defaultValue} otherwise
     * @throws IllegalArgumentException if key is null
     */
    public V getOrDefault(K key, V defaultValue) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        try {
            return get(key);
        } catch (NoSuchElementException e) {
            return defaultValue;
        }
    }

    /**
     * Returns whether or not the key is in the map.
     *
     * @param key the key to search for in the map
     * @return true if the key is contained within the map, false
     * otherwise
     * @throws IllegalArgumentException if key is null
     */
    public boolean containsKey(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key is null");
        }
        try {
            get(key);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Returns a Set view of the keys contained in this map.
     *
     * @return the set of keys in this map
     */
    public Set<K> keySet() {
        HashSet<K> s = new HashSet<>();
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null && !table[i].isRemoved()) {
                s.add(table[i].getKey());
            }
        }
        return s;
    }

    /**
     * Returns a List view of the values contained in this map, ordered by
     * increasing backing-array index.
     *
     * @return list of values in this map
     */
    public List<V> values() {
        ArrayList<V> t = new ArrayList<>();
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null && !table[i].isRemoved()) {
                t.add(table[i].getValue());
            }
        }
        return t;
    }

    /**
     * Resize the backing table to length, disregarding load factor (the
     * table is resized to the specified length even if doing so leaves it
     * above {@code MAX_LOAD_FACTOR}).
     *
     * @param length new length of the backing table
     * @throws IllegalArgumentException if length is less than the
     *                                            number of items in the hash
     *                                            map
     */
    @SuppressWarnings("unchecked")
    public void resizeBackingTable(int length) {
        if (length < size) {
            throw new IllegalArgumentException("Length must be greater than current size");
        }
        MapEntry<K, V>[] t = (MapEntry<K, V>[]) new MapEntry[length];
        for (int i = 0; i < table.length; i++) {
            if (table[i] == null || table[i].isRemoved()) {
                continue;
            }
            int index = Math.abs(table[i].getKey().hashCode() % t.length);
            for (int j = 0; j < t.length; j++) {
                int cur = (index + j) % t.length;
                if (t[cur] == null) {
                    t[cur] = table[i];
                    break;
                }
            }
        }
        table = t;
    }

    /**
     * Clears the map, resetting the table to a new array of INITIAL_CAPACITY
     * and resetting the size. Runs in O(1).
     */
    @SuppressWarnings("unchecked")
    public void clear() {
        table = (MapEntry<K, V>[]) new MapEntry[INITIAL_CAPACITY];
        size = 0;
    }

    /**
     * Returns the backing table of the map.
     *
     * @return the table of the map
     */
    public MapEntry<K, V>[] getTable() {
        return table;
    }

    /**
     * Returns the size of the map.
     *
     * @return the size of the map
     */
    public int size() {
        return size;
    }

    /**
     * Returns an iterator of all keys in the HashMap. The order should be the
     * order they appear in the array from left to right.
     * <p>
     * Must be done in O(1) auxiliary space.
     *
     * @return an iterator of all keys in the HashMap
     * @implNote you may create a private inner class to implement {@link Iterator}
     */
    public Iterator<K> iterator() {
        return new MapIterator();
    }

    /**
     * Inner class that implements the iterator
     */
    private class MapIterator implements Iterator<K> {
        private int index = 0;
        private int count = 0;

        /**
         * Checks if iterator has next element
         * @return whether iterator has next element
         */
        public boolean hasNext() {
            return count < size;
        }

        /**
         * Iterates to next element in the hashMap
         * @return next key
         */
        public K next() {
            if (!hasNext()) {
                throw new NoSuchElementException("There is no next element");
            }
            while (table[index] == null || table[index].isRemoved()) {
                index++;
            }
            K key = table[index].getKey();
            index++;
            count++;
            return key;
        }
    }
}
