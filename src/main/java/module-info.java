/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

/**
 * Primitive and object collections for Java 25.
 *
 * <h2>Choosing a collection</h2>
 * The same choices apply to primitive and object variants unless a type is named explicitly.
 * For example, {@code Short2FloatMap} uses {@code short} keys and {@code float} values.
 *
 * <h3>Maps and sets</h3>
 * <ul>
 * <li>Use {@code create()} for exact lookups and membership tests when order does not matter.
 * Numeric maps offer {@code addAndGet} for counters. Boolean maps offer {@code flip} for toggles.
 * <li>Use {@code linked()} to preserve insertion order or move entries to either end.
 * Use {@code tree()} for sorted scans and neighbor searches. Its B+ tree links leaves for sequential traversal.
 * <li>Use {@code copyOf} for repeated lookups after updates stop. Unmodifiable hash maps reserve empty
 * slots to shorten searches. Byte-keyed hash maps instead pack copied values in key order.
 * <li>For dense non-negative IDs, {@link com.cleanroommc.vectra.set.ints.IntBitSet} uses one bit per possible ID.
 * Prefer a hash set for widely spaced IDs. Byte hash sets cover the entire byte range with a fixed bitmap.
 * <li>For enum keys, {@code forEnum} indexes by ordinal. Storage depends on the number of declared constants.
 * <li>Object hash collections use {@code equals} by default. Use {@code identity()} to distinguish equal instances
 * or {@code weak()} to allow collection of unused keys or elements. A value that refers to its key keeps it alive.
 * </ul>
 *
 * <h3>Lists and queues</h3>
 * <ul>
 * <li>Use an array list for indexed reads and appends. For a queue or stack, a circular deque can remove
 * from either end without shifting elements. Boolean lists and deques pack values into bits.
 * <li>Use a heap priority queue to repeatedly remove the first element in comparator or natural order.
 * The heap keeps that element at its root.
 * <li>Use a weak object sequence for listeners. It preserves registration order while allowing garbage collection
 * to remove listeners, so indices would be unstable.
 * </ul>
 *
 * <h3>Specialized lookups</h3>
 * <ul>
 * <li>Use a bimap for one-to-one lookups in both directions. A multimap groups values by key.
 * List groups preserve order and duplicates. Set groups index distinct values for membership tests.
 * <li>Use a table to look up a cell by two coordinates without creating a key object or a map per row.
 * With two {@code int} coordinates, dense grids can use a flat array after {@code copyOf}.
 * <li>Use {@link com.cleanroommc.vectra.api.text.PrefixSet} or a prefix map to match the start of a key.
 * Use {@link com.cleanroommc.vectra.api.text.SuffixSet} or a suffix map for substrings anywhere in a key.
 * </ul>
 *
 * <h3>Traversal</h3>
 * Use primitive streams to filter or aggregate values without boxing. For a map scan that needs both keys
 * and values, use a cursor or {@code forEach} to avoid a second lookup per entry.
 *
 * <h3>Shared access</h3>
 * Use concurrent maps and sets when threads update individual keys or elements. Each such operation is atomic.
 * Use stamped lists when indexed reads outnumber writes. Optimistic reads usually avoid locking, while
 * iteration copies a snapshot.
 *
 * <p>See the <a href="https://github.com/CleanroomMC/Vectra/blob/master/docs/1.0.0/README.md">benchmarks</a>
 * for operation timings, throughput and memory use.
 */
module com.cleanroommc.vectra {

    exports com.cleanroommc.vectra;
    exports com.cleanroommc.vectra.api;
    exports com.cleanroommc.vectra.api.bimap.bytes;
    exports com.cleanroommc.vectra.api.bimap.chars;
    exports com.cleanroommc.vectra.api.bimap.doubles;
    exports com.cleanroommc.vectra.api.bimap.floats;
    exports com.cleanroommc.vectra.api.bimap.ints;
    exports com.cleanroommc.vectra.api.bimap.longs;
    exports com.cleanroommc.vectra.api.bimap.objs;
    exports com.cleanroommc.vectra.api.bimap.shorts;
    exports com.cleanroommc.vectra.api.collection.booleans;
    exports com.cleanroommc.vectra.api.collection.bytes;
    exports com.cleanroommc.vectra.api.collection.chars;
    exports com.cleanroommc.vectra.api.collection.doubles;
    exports com.cleanroommc.vectra.api.collection.floats;
    exports com.cleanroommc.vectra.api.collection.ints;
    exports com.cleanroommc.vectra.api.collection.longs;
    exports com.cleanroommc.vectra.api.collection.objs;
    exports com.cleanroommc.vectra.api.collection.shorts;
    exports com.cleanroommc.vectra.api.function;
    exports com.cleanroommc.vectra.api.list.booleans;
    exports com.cleanroommc.vectra.api.list.bytes;
    exports com.cleanroommc.vectra.api.list.chars;
    exports com.cleanroommc.vectra.api.list.doubles;
    exports com.cleanroommc.vectra.api.list.floats;
    exports com.cleanroommc.vectra.api.list.ints;
    exports com.cleanroommc.vectra.api.list.longs;
    exports com.cleanroommc.vectra.api.list.objs;
    exports com.cleanroommc.vectra.api.list.shorts;
    exports com.cleanroommc.vectra.api.map.bytes;
    exports com.cleanroommc.vectra.api.map.chars;
    exports com.cleanroommc.vectra.api.map.doubles;
    exports com.cleanroommc.vectra.api.map.floats;
    exports com.cleanroommc.vectra.api.map.ints;
    exports com.cleanroommc.vectra.api.map.longs;
    exports com.cleanroommc.vectra.api.map.objs;
    exports com.cleanroommc.vectra.api.map.shorts;
    exports com.cleanroommc.vectra.api.multimap.bytes;
    exports com.cleanroommc.vectra.api.multimap.chars;
    exports com.cleanroommc.vectra.api.multimap.doubles;
    exports com.cleanroommc.vectra.api.multimap.floats;
    exports com.cleanroommc.vectra.api.multimap.ints;
    exports com.cleanroommc.vectra.api.multimap.longs;
    exports com.cleanroommc.vectra.api.multimap.objs;
    exports com.cleanroommc.vectra.api.multimap.shorts;
    exports com.cleanroommc.vectra.api.queue.booleans;
    exports com.cleanroommc.vectra.api.queue.bytes;
    exports com.cleanroommc.vectra.api.queue.chars;
    exports com.cleanroommc.vectra.api.queue.doubles;
    exports com.cleanroommc.vectra.api.queue.floats;
    exports com.cleanroommc.vectra.api.queue.ints;
    exports com.cleanroommc.vectra.api.queue.longs;
    exports com.cleanroommc.vectra.api.queue.objs;
    exports com.cleanroommc.vectra.api.queue.shorts;
    exports com.cleanroommc.vectra.api.set.bytes;
    exports com.cleanroommc.vectra.api.set.chars;
    exports com.cleanroommc.vectra.api.set.doubles;
    exports com.cleanroommc.vectra.api.set.floats;
    exports com.cleanroommc.vectra.api.set.ints;
    exports com.cleanroommc.vectra.api.set.longs;
    exports com.cleanroommc.vectra.api.set.objs;
    exports com.cleanroommc.vectra.api.set.shorts;
    exports com.cleanroommc.vectra.api.table.bytes;
    exports com.cleanroommc.vectra.api.table.chars;
    exports com.cleanroommc.vectra.api.table.doubles;
    exports com.cleanroommc.vectra.api.table.floats;
    exports com.cleanroommc.vectra.api.table.ints;
    exports com.cleanroommc.vectra.api.table.longs;
    exports com.cleanroommc.vectra.api.table.objs;
    exports com.cleanroommc.vectra.api.table.shorts;
    exports com.cleanroommc.vectra.api.text;
    exports com.cleanroommc.vectra.api.trait;
    exports com.cleanroommc.vectra.bimap.bytes;
    exports com.cleanroommc.vectra.bimap.chars;
    exports com.cleanroommc.vectra.bimap.doubles;
    exports com.cleanroommc.vectra.bimap.floats;
    exports com.cleanroommc.vectra.bimap.ints;
    exports com.cleanroommc.vectra.bimap.longs;
    exports com.cleanroommc.vectra.bimap.objs;
    exports com.cleanroommc.vectra.bimap.shorts;
    exports com.cleanroommc.vectra.concurrent.bytes;
    exports com.cleanroommc.vectra.concurrent.chars;
    exports com.cleanroommc.vectra.concurrent.doubles;
    exports com.cleanroommc.vectra.concurrent.floats;
    exports com.cleanroommc.vectra.concurrent.ints;
    exports com.cleanroommc.vectra.concurrent.longs;
    exports com.cleanroommc.vectra.concurrent.objs;
    exports com.cleanroommc.vectra.concurrent.refs;
    exports com.cleanroommc.vectra.concurrent.shorts;
    exports com.cleanroommc.vectra.enums;
    exports com.cleanroommc.vectra.list.booleans;
    exports com.cleanroommc.vectra.list.bytes;
    exports com.cleanroommc.vectra.list.chars;
    exports com.cleanroommc.vectra.list.doubles;
    exports com.cleanroommc.vectra.list.floats;
    exports com.cleanroommc.vectra.list.ints;
    exports com.cleanroommc.vectra.list.longs;
    exports com.cleanroommc.vectra.list.objs;
    exports com.cleanroommc.vectra.list.shorts;
    exports com.cleanroommc.vectra.map.bytes;
    exports com.cleanroommc.vectra.map.chars;
    exports com.cleanroommc.vectra.map.doubles;
    exports com.cleanroommc.vectra.map.floats;
    exports com.cleanroommc.vectra.map.ints;
    exports com.cleanroommc.vectra.map.longs;
    exports com.cleanroommc.vectra.map.objs;
    exports com.cleanroommc.vectra.map.refs;
    exports com.cleanroommc.vectra.map.shorts;
    exports com.cleanroommc.vectra.memoize;
    exports com.cleanroommc.vectra.multimap.bytes;
    exports com.cleanroommc.vectra.multimap.chars;
    exports com.cleanroommc.vectra.multimap.doubles;
    exports com.cleanroommc.vectra.multimap.floats;
    exports com.cleanroommc.vectra.multimap.ints;
    exports com.cleanroommc.vectra.multimap.longs;
    exports com.cleanroommc.vectra.multimap.objs;
    exports com.cleanroommc.vectra.multimap.shorts;
    exports com.cleanroommc.vectra.queue.booleans;
    exports com.cleanroommc.vectra.queue.bytes;
    exports com.cleanroommc.vectra.queue.chars;
    exports com.cleanroommc.vectra.queue.doubles;
    exports com.cleanroommc.vectra.queue.floats;
    exports com.cleanroommc.vectra.queue.ints;
    exports com.cleanroommc.vectra.queue.longs;
    exports com.cleanroommc.vectra.queue.objs;
    exports com.cleanroommc.vectra.queue.shorts;
    exports com.cleanroommc.vectra.set.bytes;
    exports com.cleanroommc.vectra.set.chars;
    exports com.cleanroommc.vectra.set.doubles;
    exports com.cleanroommc.vectra.set.floats;
    exports com.cleanroommc.vectra.set.ints;
    exports com.cleanroommc.vectra.set.longs;
    exports com.cleanroommc.vectra.set.objs;
    exports com.cleanroommc.vectra.set.refs;
    exports com.cleanroommc.vectra.set.shorts;
    exports com.cleanroommc.vectra.table.bytes;
    exports com.cleanroommc.vectra.table.chars;
    exports com.cleanroommc.vectra.table.doubles;
    exports com.cleanroommc.vectra.table.floats;
    exports com.cleanroommc.vectra.table.ints;
    exports com.cleanroommc.vectra.table.longs;
    exports com.cleanroommc.vectra.table.objs;
    exports com.cleanroommc.vectra.table.shorts;
    exports com.cleanroommc.vectra.text;
    exports com.cleanroommc.vectra.weak.objs;
    exports com.cleanroommc.vectra.weak.refs;

}
