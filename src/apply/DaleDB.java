package apply;
import implement.HashMap;
import refactor.TreeMap;
import refactor.TreeMapNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class DaleDB implements StaticDaleDB {
    private HashMap<String, TreeMap<Long, DaleRecord>> table = new HashMap<>();
    private int size = 0;
    private HashMap<String, PondNode> access = new HashMap<>();
    private PondNode head = null; //least recently accessed pond
    private PondNode tail = null;  //most recently accessed pond

    /**
     * Helper method to update most recently accessed ponds.
     * @param pond pond to update
     */
    private void updateAccess(String pond) {
        if (!access.containsKey(pond)) {
            PondNode newNode = new PondNode(pond);
            access.put(pond, newNode);
            if (head == null) {
                head = newNode;
                tail = newNode;
            } else {
                tail.next = newNode;
                newNode.prev = tail;
                tail = newNode;
            }
        } else {
            moveToFront(pond);
        }
    }

    /**
     * Helper method to remove a pond from access list.
     * @param pond pond to remove
     */
    private void removePond(String pond) {
        PondNode cur = access.get(pond);
        access.remove(pond);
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
     * Helper method to move accessed pond to head of recently accessed list.
     * @param pond pond to move
     */
    private void moveToFront(String pond) {
        PondNode cur = access.get(pond);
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
    public DaleRecord putRecord(DaleRecord daleRecord) {
        if (daleRecord == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        String pond = daleRecord.pond();
        Long time = daleRecord.timestamp();
        TreeMap<Long, DaleRecord> pondMap = table.getOrDefault(pond, null);
        if (pondMap == null) {
            TreeMap<Long, DaleRecord> tree = new TreeMap<>();
            tree.put(time, daleRecord);
            table.put(pond, tree);
            size++;
            updateAccess(pond);
            return null;
        }
        updateAccess(pond);
        return pondMap.put(time, daleRecord);
    }

    @Override
    public DaleRecord deleteRecord(String pond, long timestamp) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond name is null");
        }
        TreeMap<Long, DaleRecord> pondMap = table.getOrDefault(pond, null);
        if (pondMap == null) {
            throw new NoSuchElementException("Record does not exist");
        } else {
            DaleRecord record = pondMap.remove(timestamp);
            if (pondMap.size() == 0) {
                table.remove(pond);
                removePond(pond);
                size--;
                return record;
            }
            updateAccess(pond);
            return record;
        }
    }

    @Override
    public DaleRecord getRecord(String pond, long timestamp) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond name is null");
        }
        TreeMap<Long, DaleRecord> pondMap = table.getOrDefault(pond, null);
        if (pondMap == null) {
            throw new NoSuchElementException("Record does not exist");
        } else {
            updateAccess(pond);
            return pondMap.get(timestamp);
        }
    }

    @Override
    public List<DaleRecord> getPond(String pond) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond name is null");
        }
        TreeMap<Long, DaleRecord> pondMap = table.getOrDefault(pond, null);
        ArrayList<DaleRecord> t = new ArrayList<>();
        if (pondMap == null) {
            return t;
        }
        updateAccess(pond);
        return pondMap.values();
    }

    @Override
    public int getPondCount() {
        return size;
    }

    @Override
    public List<DaleRecord> getRecordRange(String pond, long start, long end) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond name is null");
        }
        TreeMap<Long, DaleRecord> pondMap = table.getOrDefault(pond, null);
        if (pondMap == null) {
            throw new NoSuchElementException("Pond does not exist");
        }
        updateAccess(pond);
        return pondMap.getRange(start, end);
    }

    @Override
    public List<DaleRecord> evict(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("Invalid number of ponds to evict");
        }
        if (size < k) {
            throw new NoSuchElementException("Invalid number of ponds to evict");
        }
        ArrayList<DaleRecord> t = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            String cur = head.pondName;
            TreeMap<Long, DaleRecord> data = table.remove(cur);
            removePond(cur);
            size--;
            t.addAll(data.values());
        }
        return t;
    }

    @Override
    public int getPeakConcurrentOccupancy(String pond) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond cannot be null");
        }
        int[] state = new int[]{0, 0};
        TreeMap<Long, DaleRecord> tree = table.getOrDefault(pond, null);
        if (tree == null) {
            throw new NoSuchElementException("Pond does not exist");
        }
        updateAccess(pond);
        TreeMapNode<Long, DaleRecord> cur = tree.getRoot();
        peak(cur, state);
        return state[1];
    }

    /**
     * Helper method to find peak concurrent occupancy.
     *
     * @param cur current node
     * @param state array of ints state[0] being maxOccupancy state[1] being currentOccupancy
     */
    private void peak(TreeMapNode<Long, DaleRecord> cur, int[] state) {
        if (cur != null) {
            peak(cur.getLeft(), state);
            DaleRecord pond = cur.getValue();
            if (pond instanceof DaleRecord.BoundaryEvent) {
                DaleRecord.BoundaryEvent record = (DaleRecord.BoundaryEvent) pond;
                if (record.type() == DaleRecord.BoundaryEvent.TransitionType.EXIT) {
                    state[0] -= record.names().size() - record.numCows();
                } else {
                    state[0] += record.names().size() - record.numCows();
                    state[1] = Math.max(state[1], state[0]);
                }
            }
            peak(cur.getRight(), state);
        }
    }

    @Override
    public String getMostFrequentVisitor(String pond) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond cannot be null");
        }
        TreeMap<Long, DaleRecord> tree = table.getOrDefault(pond, null);
        if (tree == null) {
            throw new NoSuchElementException("Pond does not exist");
        }
        updateAccess(pond);
        HashMap<String, Integer> map = new HashMap<>();
        String[] max = new String[]{""};
        int[] curMax = new int[]{0};
        visitor(map, tree.getRoot(), max, curMax);
        if (max[0].isEmpty()) {
            return null;
        }
        return max[0];
    }

    /**
     * Helper method to get most frequent visitor.
     * @param map hashmap of visitors and times they've visited the pond
     * @param cur current TreeMapNode
     * @param max current most frequent visitor
     * @param curMax current most number of visits
     */
    private void visitor(HashMap<String, Integer> map, TreeMapNode<Long, DaleRecord> cur, String[] max, int[] curMax) {
        if (cur == null) {
            return;
        }
        if (cur.getValue() instanceof DaleRecord.BoundaryEvent) {
            DaleRecord.BoundaryEvent record = (DaleRecord.BoundaryEvent) cur.getValue();
            if (record.type() == DaleRecord.BoundaryEvent.TransitionType.ENTRANCE) {
                for (int i = 0; i < record.names().size(); i++) {
                    String name = record.names().get(i);
                    int x = map.getOrDefault(name, 0);
                    x++;
                    if (x > curMax[0]) {
                        max[0] = name;
                        curMax[0] = x;
                    }
                    map.put(name, x);
                }
            }
        }
        visitor(map, cur.getLeft(), max, curMax);
        visitor(map, cur.getRight(), max, curMax);
    }

    @Override
    public HashMap<Long, List<Long>> mergeReports(String pond) {
        if (pond == null) {
            throw new IllegalArgumentException("Pond cannot be null");
        }
        TreeMap<Long, DaleRecord> tree = table.getOrDefault(pond, null);
        if (tree == null) {
            throw new NoSuchElementException("Pond does not exist");
        }
        updateAccess(pond);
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
            String duck = iterator.next();
            List<Long> timestamps = time.get(duck);
            List<Double> weights = map.get(duck);
            Long timestamp = timestamps.remove(timestamps.size() - 1);
            timeMap.put(timestamp, timestamps);
            DaleRecord.FishReport newRecord = new DaleRecord.FishReport(pond, timestamp, duck, weights);
            tree.put(timestamp, newRecord);
        }
        return timeMap;
    }

    /**
     * Helper method to merge all FishReports
     * @param cur current node
     * @param map map of each duck and all fish weights
     * @param time map of each duck and all timestamps
     * @param allTime list of all timestamps
     */
    private void merge(TreeMapNode<Long, DaleRecord> cur, HashMap<String,
            List<Double>> map, HashMap<String, List<Long>> time, List<Long> allTime) {
        if (cur == null) {
            return;
        }
        merge(cur.getLeft(), map, time, allTime);
        if (cur.getValue() instanceof DaleRecord.FishReport) {
            DaleRecord.FishReport report = (DaleRecord.FishReport) cur.getValue();
            List<Double> curList = map.getOrDefault(report.duck(), new ArrayList<>());
            curList.addAll(report.weights());
            map.put(report.duck(), curList);
            List<Long> t = time.getOrDefault(report.duck(), new ArrayList<>());
            t.add(report.timestamp());
            time.put(report.duck(), t);
            allTime.add(report.timestamp());
        }
        merge(cur.getRight(), map, time, allTime);
    }

    /**
     * Inner class to store pond in doubly linked list access.
     */
    private class PondNode {
        private String pondName;
        private PondNode prev;
        private PondNode next;

        /**
         * Constructor for PondNode class.
         * @param pondName name of pond
         */
        public PondNode(String pondName) {
            this.pondName = pondName;
        }
    }
}
