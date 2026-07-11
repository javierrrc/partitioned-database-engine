package apply;

import java.util.List;

/**
 * Represents a record stored in the partition store.
 * <p>
 * Each record is associated with a partition and a timestamp.
 * PartitionRecord is a sealed interface, implemented only by the record types
 * needed for the system: {@link AccessEvent} and {@link ReadingBatch}.
 *
 * @version 1.0
 */
public sealed interface PartitionRecord permits PartitionRecord.AccessEvent, PartitionRecord.ReadingBatch {

    /**
     * Returns the partition ID associated with this record.
     * <p>
     * The partition key determines the logical grouping of records.
     *
     * @return the partition
     */
    String partition();

    /**
     * Returns the timestamp associated with this record.
     * <p>
     * The timestamp serves as the sort key for all records within a partition,
     * marking the chronological order of events.
     *
     * @return the timestamp
     * @apiNote events have millisecond latency and are unique, given that
     * they are located within the same partition.
     */
    Long timestamp();

    /**
     * Represents an arrival or departure event within a partition.
     * <p>
     * The record contains information of either an entrance or exit
     * transition occurring at the partition boundary.
     * <p>
     * These records are relevant for the following analytical queries:
     * <ul>
     *   <li>{@link StaticPartitionStore#getPeakConcurrentOccupancy(String)}</li>
     *   <li>{@link StaticPartitionStore#getMostFrequentActor(String)}</li>
     * </ul>
     *
     * @param partition the partition key (partition ID)
     * @param timestamp the sort key (event time)
     * @param type boundary transition of enum type {@link AccessType AccessType}
     * @param actorIds the list of actor IDs that crossed the boundary
     * @param numExcluded the number of actors present in the event but not
     *                     counted toward occupancy (e.g. escorts/service
     *                     actors accompanying the primary crossing) — this
     *                     count is subtracted from {@code actorIds.size()},
     *                     not added, when computing occupancy
     */
    record AccessEvent(String partition, Long timestamp, AccessType type, List<String> actorIds, Integer numExcluded)
            implements PartitionRecord {
        public enum AccessType {
            ENTRANCE,
            EXIT
        }
    }

    /**
     * Represents a batch of readings ingested from a source within a partition.
     * <p>
     * The record contains a source's reported readings, batched together.
     * <p>
     * These records are relevant for the following analytical queries:
     * <ul>
     *   <li>{@link StaticPartitionStore#mergeReadings(String)}</li>
     * </ul>
     * @param partition the partition key (partition ID)
     * @param timestamp the sort key (event time)
     * @param sourceId the ID of the source that reported this batch
     * @param readings the list of readings reported by this source
     */
    record ReadingBatch(String partition, Long timestamp, String sourceId, List<Double> readings)
            implements PartitionRecord { }

}
