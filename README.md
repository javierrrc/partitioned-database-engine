# Partitioned Database Engine

A small in-memory database engine built from scratch on custom data structures — no `java.util.Map`, no `java.util.TreeMap`. Records are partitioned by key, sorted by timestamp within each partition, and least-recently-used partitions are evicted under memory pressure.

## Architecture

The engine is built in three layers, each depending only on the one below it:

```
PartitionStore       LRU-evicting partitioned record store
  │
  ├── HashMap<K,V>   linear-probing hash table
  └── TreeMap<K,V>   AVL-backed sorted map
        └── AVL<T>   self-balancing binary search tree
```

- **`implement/HashMap<K,V>`** — an open-addressing hash table using linear probing for collision resolution, with lazy deletion (tombstone) markers and dynamic resizing on load factor.
- **`refactor/AVL<T>`** and **`refactor/TreeMap<K,V>`** — a generic AVL tree, refactored into a sorted map (`TreeMap`) that supports ordered range queries in `O(log n + k)`.
- **`apply/PartitionStore`** — a database of records grouped into partitions. Each partition is a `TreeMap<Long, PartitionRecord>` keyed by timestamp; partitions are tracked in a doubly linked access list for O(1) LRU eviction. Records are `PartitionRecord`, a sealed interface with two variants: `AccessEvent` (entrance/exit transitions across a partition boundary) and `ReadingBatch` (batched readings from a source).

## Features

- Point lookups, inserts, and deletes in `O(log n)` per partition
- Ordered range queries (`getRecordRange`) over a partition
- LRU eviction of the `k` least-recently-accessed partitions
- Analytical queries over a partition's history: peak concurrent occupancy, most frequent actor, and merging of batched readings into consolidated records

## Roadmap

The current engine is in-memory and single-process. Planned extensions, roughly in order:

### Durability — write-ahead log
Writes are currently lost on restart. A write-ahead log (WAL) would make `PartitionStore`
crash-recoverable, following the same principle used by SQLite, Postgres, and most LSM-based
engines:
- every `putRecord` / `deleteRecord` call appends an entry to an on-disk log before it's
  applied to the in-memory partition maps
- on startup, the log is replayed to reconstruct state
- a `checkpoint()` method periodically snapshots in-memory state to disk and truncates the
  replayed portion of the log, bounding recovery time

### Performance — benchmark suite
Runtime complexity is documented today (`@implSpec` on every method) but not yet measured.
A JMH benchmark suite would:
- measure `putRecord` throughput, `getRecord` vs. `getRecordRange` latency, and `evict(k)`
  eviction cost as partition count and records-per-partition scale
- publish the resulting throughput/latency graphs in this README, so the complexity claims
  above are backed by numbers rather than asserted

### Distribution — network layer
Wrapping the engine in a server would let it run as a standalone service instead of an
embedded library:
- a TCP server exposing a small binary protocol over the existing put/get/delete/range/evict
  operations
- a thread pool for handling concurrent client connections
- a companion client library (`connect` / `put` / `get` / `delete`) for talking to the server

None of this is implemented yet — this section documents direction, not a timeline.

## Build

No build tool yet — compiles directly with `javac`:

```
javac -d out src/**/*.java
```

## Usage

```java
StaticTreeMap<Integer, String> map = Main.getTreeMapInstance();
map.put(1, "a");

StaticPartitionStore db = Main.getPartitionStoreInstance();
db.putRecord(new PartitionRecord.ReadingBatch("partition-1", 100L, "source-1", List.of(1.2, 3.4)));
```
