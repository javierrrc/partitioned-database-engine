package WAL;
import apply.PartitionRecord;

public class LogEntry {
    public enum Type {PUT, DELETE}

    private final Type type;
    private final PartitionRecord record;
    private final String partition;
    private final long timestamp;

    /**
     * Constructor for PUT log operation
     * @param record record to put
     */
    public LogEntry (PartitionRecord record) {
        this.type = Type.PUT; 
        this.record = record;
        partition = null;
        timestamp = -1;
    }

    /**
     * Constructor for DELETE log operation
     * @param record
     */
    public LogEntry (String partition, long timestamp) {
        this.type = Type.DELETE;
        record = null;
        this.partition = partition;
        this.timestamp = timestamp;
    }

    /**
     * PUT log entry
     * @param record record to PUT
     * @return PUT log entry
     */
    public static LogEntry put(PartitionRecord record) {
        return new LogEntry(record);
    }

    /**
     * DELETE log entry
     * @param partition partition to delete from
     * @param timestamp timestamp to delete
     * @return DELETE log entry
     */
    public static LogEntry delete(String partition, long timestamp) {
        return new LogEntry(partition, timestamp);
    }

    /**
     * Getter for entry type
     * @return entry type
     */
    public Type getType() {
        return this.type;
    }

    /**
     * Getter for record
     * @return record
     */
    public PartitionRecord getRecord() {
        return this.record;
    }

    /**
     * Getter for partition
     * @return partition
     */
    public String getPartition() {
        return this.partition;
    }

    /**
     * Getter for timestamp
     * @return timestamp
     */
    public long getTimeStamp() {
        return this.timestamp;
    }
}
