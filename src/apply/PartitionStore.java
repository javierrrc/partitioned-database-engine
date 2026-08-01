package apply;
import implement.HashMap;
import refactor.TreeMap;
import refactor.TreeMapNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class PartitionStore implements StaticPartitionStore {
    private HashMap<String, TreeMap<Long, PartitionRecord>> partitions = new HashMap<>();
    private int size = 0;
    private HashMap<String, PartitionNode> access = new HashMap<>();
    private PartitionNode head = null; //least recently accessed partition
    private PartitionNode tail = null;  //most recently accessed partition

    /**
     * Helper method to update most recently accessed partitions.
     * @param partition partition to update
     */
    private void updateAccess(String partition) {
        if (!access.containsKey(partition)) {
            PartitionNode newNode = new PartitionNode(partition);
            access.put(partition, newNode);
            if (head == null) {
                head = newNode;
                tail = newNode;
            } else {
                tail.next = newNode;
                newNode.prev = tail;
                tail = newNode;
            }
        } else {
            moveToFront(partition);
        }
    }

    /**
     * Helper method to remove a partition from access list.
     * @param partition partition to remove
     */
    private void removePartition(String partition) {
        PartitionNode cur = access.get(partition);
        access.remove(partition);
        if (cur.prev != null) {
            cur.prev.next = cur.next;
        } else {
            head = cur.next;
        }
        if (cur.next != null) {
            cur.next.prev = cur.prev;
        } else {
            tail = cur.prev;
        }
    }

    /**
     * Helper method to move accessed partition to head of recently accessed list.
     * @param partition partition to move
     */
    private void moveToFront(String partition) {
        PartitionNode cur = access.get(partition);
        if (tail == cur) {
            return;
        }
        if (cur.prev != null) {
            cur.prev.next = cur.next;
        } else {
            head = cur.next;
        }
        if (cur.next != null) {
            cur.next.prev = cur.prev;
        }
        tail.next = cur;
        cur.prev = tail;
        cur.next = null;
        tail = cur;
    }

    @Override
    public PartitionRecord putRecord(PartitionRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        String partition = record.partition();
        Long time = record.timestamp();
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        if (partitionMap == null) {
            TreeMap<Long, PartitionRecord> tree = new TreeMap<>();
            tree.put(time, record);
            partitions.put(partition, tree);
            size++;
            updateAccess(partition);
            return null;
        }
        updateAccess(partition);
        return partitionMap.put(time, record);
    }

    /**
     * Returns whether or not the record exists in the store
     * @param partition partition key of record
     * @param timestamp sort key of record
     * @return true if exists, false if not
     */
    public boolean containsRecord(String partition, long timestamp) {
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        if (partitionMap == null) {
            return false;
        } else {
            try {
                partitionMap.get(timestamp);
            } catch(NoSuchElementException e) {
                return false;
            }
            return true;
        }
    }

    @Override
    public PartitionRecord deleteRecord(String partition, long timestamp) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition name is null");
        }
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        if (partitionMap == null) {
            throw new NoSuchElementException("Record does not exist");
        } else {
            PartitionRecord record = partitionMap.remove(timestamp);
            if (partitionMap.size() == 0) {
                partitions.remove(partition);
                removePartition(partition);
                size--;
                return record;
            }
            updateAccess(partition);
            return record;
        }
    }

    @Override
    public PartitionRecord getRecord(String partition, long timestamp) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition name is null");
        }
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        if (partitionMap == null) {
            throw new NoSuchElementException("Record does not exist");
        } else {
            updateAccess(partition);
            return partitionMap.get(timestamp);
        }
    }

    @Override
    public List<PartitionRecord> getPartition(String partition) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition name is null");
        }
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        ArrayList<PartitionRecord> t = new ArrayList<>();
        if (partitionMap == null) {
            return t;
        }
        updateAccess(partition);
        return partitionMap.values();
    }

    @Override
    public int getPartitionCount() {
        return size;
    }

    @Override
    public List<PartitionRecord> getRecordRange(String partition, long start, long end) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition name is null");
        }
        TreeMap<Long, PartitionRecord> partitionMap = partitions.getOrDefault(partition, null);
        if (partitionMap == null) {
            throw new NoSuchElementException("Partition does not exist");
        }
        updateAccess(partition);
        return partitionMap.getRange(start, end);
    }

    @Override
    public List<PartitionRecord> evict(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("Invalid number of partitions to evict");
        }
        if (size < k) {
            throw new NoSuchElementException("Invalid number of partitions to evict");
        }
        ArrayList<PartitionRecord> t = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            String cur = head.partitionKey;
            TreeMap<Long, PartitionRecord> data = partitions.remove(cur);
            removePartition(cur);
            size--;
            t.addAll(data.values());
        }
        return t;
    }

    @Override
    public int getPeakConcurrentOccupancy(String partition) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition cannot be null");
        }
        int[] state = new int[]{0, 0};
        TreeMap<Long, PartitionRecord> tree = partitions.getOrDefault(partition, null);
        if (tree == null) {
            throw new NoSuchElementException("Partition does not exist");
        }
        updateAccess(partition);
        TreeMapNode<Long, PartitionRecord> cur = tree.getRoot();
        peak(cur, state);
        return state[1];
    }

    /**
     * Helper method to find peak concurrent occupancy.
     *
     * @param cur current node
     * @param state array of ints state[0] being maxOccupancy state[1] being currentOccupancy
     */
    private void peak(TreeMapNode<Long, PartitionRecord> cur, int[] state) {
        if (cur != null) {
            peak(cur.getLeft(), state);
            PartitionRecord value = cur.getValue();
            if (value instanceof PartitionRecord.AccessEvent) {
                PartitionRecord.AccessEvent event = (PartitionRecord.AccessEvent) value;
                // numExcluded is subtracted, not added: it counts actors present in
                // the event but not tallied toward occupancy (see AccessEvent javadoc).
                if (event.type() == PartitionRecord.AccessEvent.AccessType.EXIT) {
                    state[0] -= event.actorIds().size() - event.numExcluded();
                } else {
                    state[0] += event.actorIds().size() - event.numExcluded();
                    state[1] = Math.max(state[1], state[0]);
                }
            }
            peak(cur.getRight(), state);
        }
    }

    @Override
    public String getMostFrequentActor(String partition) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition cannot be null");
        }
        TreeMap<Long, PartitionRecord> tree = partitions.getOrDefault(partition, null);
        if (tree == null) {
            throw new NoSuchElementException("Partition does not exist");
        }
        updateAccess(partition);
        HashMap<String, Integer> map = new HashMap<>();
        String[] max = new String[]{""};
        int[] curMax = new int[]{0};
        countActor(map, tree.getRoot(), max, curMax);
        if (max[0].isEmpty()) {
            return null;
        }
        return max[0];
    }

    /**
     * Helper method to get most frequent actor.
     * @param map hashmap of actors and times they've accessed the partition
     * @param cur current TreeMapNode
     * @param max current most frequent actor
     * @param curMax current most number of accesses
     */
    private void countActor(HashMap<String, Integer> map, TreeMapNode<Long, PartitionRecord> cur, String[] max, int[] curMax) {
        if (cur == null) {
            return;
        }
        if (cur.getValue() instanceof PartitionRecord.AccessEvent) {
            PartitionRecord.AccessEvent event = (PartitionRecord.AccessEvent) cur.getValue();
            if (event.type() == PartitionRecord.AccessEvent.AccessType.ENTRANCE) {
                for (int i = 0; i < event.actorIds().size(); i++) {
                    String actorId = event.actorIds().get(i);
                    int x = map.getOrDefault(actorId, 0);
                    x++;
                    if (x > curMax[0]) {
                        max[0] = actorId;
                        curMax[0] = x;
                    }
                    map.put(actorId, x);
                }
            }
        }
        countActor(map, cur.getLeft(), max, curMax);
        countActor(map, cur.getRight(), max, curMax);
    }

    @Override
    public HashMap<Long, List<Long>> mergeReadings(String partition) {
        if (partition == null) {
            throw new IllegalArgumentException("Partition cannot be null");
        }
        TreeMap<Long, PartitionRecord> tree = partitions.getOrDefault(partition, null);
        if (tree == null) {
            throw new NoSuchElementException("Partition does not exist");
        }
        updateAccess(partition);
        HashMap<String, List<Double>> map = new HashMap<>();
        HashMap<String, List<Long>> time = new HashMap<>();
        ArrayList<Long> allTime = new ArrayList<>();
        merge(tree.getRoot(), map, time, allTime);
        for (int i = 0; i < allTime.size(); i++) {
            tree.remove(allTime.get(i));
        }
        HashMap<Long, List<Long>> timeMap = new HashMap<>();
        Iterator<String> iterator = map.iterator();
        while (iterator.hasNext()) {
            String sourceId = iterator.next();
            List<Long> timestamps = time.get(sourceId);
            List<Double> readings = map.get(sourceId);
            Long timestamp = timestamps.remove(timestamps.size() - 1);
            timeMap.put(timestamp, timestamps);
            PartitionRecord.ReadingBatch newRecord = new PartitionRecord.ReadingBatch(partition, timestamp, sourceId, readings);
            tree.put(timestamp, newRecord);
        }
        return timeMap;
    }

    /**
     * Helper method to merge all ReadingBatches
     * @param cur current node
     * @param map map of each source and all readings
     * @param time map of each source and all timestamps
     * @param allTime list of all timestamps
     */
    private void merge(TreeMapNode<Long, PartitionRecord> cur, HashMap<String,
            List<Double>> map, HashMap<String, List<Long>> time, List<Long> allTime) {
        if (cur == null) {
            return;
        }
        merge(cur.getLeft(), map, time, allTime);
        if (cur.getValue() instanceof PartitionRecord.ReadingBatch) {
            PartitionRecord.ReadingBatch batch = (PartitionRecord.ReadingBatch) cur.getValue();
            List<Double> curList = map.getOrDefault(batch.sourceId(), new ArrayList<>());
            curList.addAll(batch.readings());
            map.put(batch.sourceId(), curList);
            List<Long> t = time.getOrDefault(batch.sourceId(), new ArrayList<>());
            t.add(batch.timestamp());
            time.put(batch.sourceId(), t);
            allTime.add(batch.timestamp());
        }
        merge(cur.getRight(), map, time, allTime);
    }

    /**
     * Inner class to store partition in doubly linked list access.
     */
    private class PartitionNode {
        private String partitionKey;
        private PartitionNode prev;
        private PartitionNode next;

        /**
         * Constructor for PartitionNode class.
         * @param partitionKey key of partition
         */
        public PartitionNode(String partitionKey) {
            this.partitionKey = partitionKey;
        }
    }
}
