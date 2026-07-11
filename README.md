# Partitioned Database Engine

A small in-memory database engine built from scratch on custom data structures — no `java.util.Map`, no `java.util.TreeMap`. Records are partitioned by key ("pond"), sorted by timestamp within each partition, and least-recently-used partitions are evicted under memory pressure.

## Architecture

The engine is built in three layers, each depending only on the one below it:

```
DaleDB              LRU-evicting partitioned record store
  │
  ├── HashMap<K,V>   linear-probing hash table
  └── TreeMap<K,V>   AVL-backed sorted map
        └── AVL<T>   self-balancing binary search tree
```

- **`implement/HashMap<K,V>`** — an open-addressing hash table using linear probing for collision resolution, with lazy deletion (tombstone) markers and dynamic resizing on load factor.
- **`refactor/AVL<T>`** and **`refactor/TreeMap<K,V>`** — a generic AVL tree, refactored into a sorted map (`TreeMap`) that supports ordered range queries in `O(log n + k)`.
- **`apply/DaleDB`** — a database of records grouped into partitions ("ponds"). Each pond is a `TreeMap<Long, DaleRecord>` keyed by timestamp; ponds are tracked in a doubly linked access list for O(1) LRU eviction. Records are `DaleRecord`, a sealed interface with two variants: `BoundaryEvent` (entrance/exit transitions) and `FishReport` (batched sensor readings).

## Features

- Point lookups, inserts, and deletes in `O(log n)` per partition
- Ordered range queries (`getRecordRange`) over a partition
- LRU eviction of the `k` least-recently-accessed partitions
- Analytical queries over a partition's history: peak concurrent occupancy, most frequent visitor, and merging of batched reports into consolidated records

## Build

No build tool yet — compiles directly with `javac`:

```
javac -d out src/**/*.java
```

## Usage

```java
StaticTreeMap<Integer, String> map = Main.getTreeMapInstance();
map.put(1, "a");

StaticDaleDB db = Main.getDaleDBInstance();
db.putRecord(new DaleRecord.FishReport("pond-1", 100L, "duck-1", List.of(1.2, 3.4)));
```
