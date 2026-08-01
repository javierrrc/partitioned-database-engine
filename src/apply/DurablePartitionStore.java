package apply;

import java.io.IOException;
import java.util.NoSuchElementException;

import WAL.WriteAheadLog;

public class DurablePartitionStore {
    private final PartitionStore store;
    private final WriteAheadLog log;

    /**
     * Constructor for durable partition store
     * @param store partition store
     * @param log write ahead log
     */
    public DurablePartitionStore(PartitionStore store, WriteAheadLog log) {
        this.store = store;
        this.log = log;
    }

    /**
     * Inserts or updates a record in the store and logs in write ahead log 
     * @param record record to put in the store
     * @return the old record if replaced; null otherwise
     * @throws IOException if write ahead log file unavailable
     */
    public PartitionRecord putRecord(PartitionRecord record) throws IOException {
        //log put in WAL
        log.writePut(record);
        //perform put in store
        return store.putRecord(record);
    }

    /**
     * Deletes record from the store and logs in write ahead log
     * @param partition partition key
     * @param timestamp sort key
     * @return the associated record
     * @throws IOException if write ahead log file unavailable
     */
    public PartitionRecord deleteRecord(String partition, long timestamp) throws IOException {
        //validate record exists
        if (!store.containsRecord(partition, timestamp)) {
            return null;
        }
        //log delete in WAL
        log.writeDelete(partition, timestamp);
        //perform delete in store
        return store.deleteRecord(partition, timestamp);
    }
}
