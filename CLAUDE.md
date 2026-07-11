# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Structure

Three independent parts, each in its own package under `src/`:
- `implement/` — `HashMap<K,V>` using linear probing (`MapEntry` is a helper).
- `refactor/` — `AVL<T>` and an AVL-backed `TreeMap<K,V>` (`AVLNode`, `TreeMapNode`, `StaticTreeMap` interface).
- `apply/` — `PartitionStore`, an LRU-evicting multi-map built on the two structures above (`PartitionRecord`, `StaticPartitionStore` interface).

`Main.java` sits in the **default (unnamed) package** and wires concrete implementations to the interfaces via two factory methods (`getTreeMapInstance()`, `getPartitionStoreInstance()`) — update these if implementation classes are renamed or replaced.

## Build

No Maven/Gradle config yet — compiles directly with `javac`:

```
javac -d out src/**/*.java
```
