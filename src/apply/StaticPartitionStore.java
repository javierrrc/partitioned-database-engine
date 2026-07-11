package apply;

import implement.HashMap;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Interface for the {@code PartitionStore} implementation.
 * <p>
 * This API functions as a database performing basic operations,
 * as well as some more complex analytical methods over records
 * grouped by partition.
 *
 * @implSpec Implementations rely on custom map structures rather
 * than a Java-provided {@link Map} implementation.
 * @version 1.0
 */
public interface StaticPartitionStore {
    /**
     * Inserts or updates a record in the store.
     *
     * @param record the {@link PartitionRecord} to insert or update
     * @return the old record if replaced; {@code null} otherwise
     * @throws IllegalArgumentException if {@code record} is {@code null}
     * @implSpec {@code O(log r)} runtime
     */
    PartitionRecord putRecord(PartitionRecord record);

    /**
     * Deletes a record from the store, given its partition and timestamp,
     * if it exists.
     *
     * @param partition the partition key (partition ID)
     * @param timestamp the sort key (event time)
     * @return the associated record
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if a matching record doesn't exist
     * @implSpec {@code O(log r)} runtime
     */
    PartitionRecord deleteRecord(String partition, long timestamp);

    /**
     * Retrieves a record from the store, given its partition and timestamp.
     *
     * @param partition the partition key (partition ID)
     * @param timestamp the sort key (event time)
     * @return the associated record
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if a matching record doesn't exist
     * @implSpec {@code O(log r)} runtime
     */
    PartitionRecord getRecord(String partition, long timestamp);

    /**
     * Retrieves all records belonging to a partition.
     * <p>
     * The returned list must be sorted in ascending order of timestamp.
     *
     * @param partition the partition key
     * @return a sorted list of all records belonging to {@code partition}
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @implSpec {@code O(r)} runtime
     */
    List<PartitionRecord> getPartition(String partition);

    /**
     * Retrieves the count of how many partitions are in the store.
     *
     * @return the number of partitions in the store
     * @implSpec {@code O(1)} runtime
     */
    int getPartitionCount();

    /**
     * Retrieves all records within a timestamp range (inclusive) belonging
     * to a partition.
     * <p>
     * The returned list must be sorted in ascending order of timestamp.
     *
     * @param partition the partition key
     * @param start the start timestamp (inclusive)
     * @param end the end timestamp (inclusive)
     * @return a sorted list of records in the {@code partition}
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if the {@code partition} doesn't exist
     * @implSpec
     * <p>{@code O(r)} runtime
     * <p>{@code O(log r)} auxiliary space
     */
    List<PartitionRecord> getRecordRange(String partition, long start, long end);

    /**
     * Evicts the {@code k} least recently accessed partitions from the store.
     * <p>
     * The removed records should be returned as a list, sorted first by
     * ascending order of eviction, and second by ascending order of
     * timestamp.
     *
     * @param k the number of partitions to evict
     * @return a list of all records removed as a result of eviction
     * @throws IllegalArgumentException if {@code k} is nonpositive
     * @throws NoSuchElementException if there are less than {@code k} partitions
     * @implSpec {@code O(kr)} runtime
     */
    List<PartitionRecord> evict(int k);

    /**
     * Evicts the least recently accessed partition from the store.
     * <p>
     * The removed records should be returned as a list, sorted by
     * ascending order of timestamp.
     *
     * @return a list of all records removed as a result of eviction
     * @throws NoSuchElementException if the store is empty
     * @implSpec {@code O(r)} runtime
     */
    default List<PartitionRecord> evict() {
        return evict(1);
    }

    /**
     * Computes the maximum concurrent occupancy of a partition.
     * <p>
     * This method should examine {@link PartitionRecord.AccessEvent}
     * records over time, taking the excluded-actor count at each
     * event occurrence into account.
     *
     * @param partition the partition key
     * @return the maximum concurrent occupancy of a partition at one time
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if {@code partition} not in store
     * @implSpec {@code O(r)} runtime
     * <p> {@code O(log r)} auxiliary space
     */
    int getPeakConcurrentOccupancy(String partition);

    /**
     * Retrieves the most frequent actor in the specified partition.
     * <p>
     * This method should examine {@link PartitionRecord.AccessEvent}
     * records over time, taking into account which actor accessed the
     * partition the most times.
     *
     * @param partition the partition key
     * @return the ID of the most frequent actor; {@code null} otherwise
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if {@code partition} not in store
     * @implSpec
     * <p> {@code O(r)} runtime

     */
    String getMostFrequentActor(String partition);

    /**
     * Merges reading batches for each source within the specified partition.
     * <p>
     * For each source, this consolidates all readings into a single record
     * at the latest timestamp, pruning older records. The latest timestamp
     * for each source's reading batch will have all lists concatenated to one
     * another in ascending order of timestamp. The result maps each latest
     * timestamp to the list of pruned timestamps for that source, also
     * sorted in ascending order.
     *
     * @param partition the partition key
     * @return a map where each key is the latest timestamp and each value
     *         is the list of timestamps that were merged into it, in
     *         ascending order
     * @throws IllegalArgumentException if {@code partition} is {@code null}
     * @throws NoSuchElementException if {@code partition} not in store
     * @implSpec {@code O(r + k log r)} runtime, where {@code k << r}
     */
    HashMap<Long, List<Long>> mergeReadings(String partition);
}
