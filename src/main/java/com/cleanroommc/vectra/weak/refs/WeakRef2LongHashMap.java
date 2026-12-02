/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.refs;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.lang.ref.ReferenceQueue;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * {@link Obj2LongMap} that holds its keys weakly and compares them by identity, like a
 * {@link java.util.WeakHashMap} keyed by {@code ==} and {@link System#identityHashCode}. Once a key is only weakly
 * reachable, the garbage collector may clear it, and its entry disappears from the map.
 *
 * <p>Equality and hashing use identity for keys.
 *
 * <p>Open addressing with linear probing and backward shift deletion. Each slot holds a weak reference to its key, the
 * key's cached hash and the value.
 *
 * <p>Reads never modify the table, so threads may read concurrently while nobody writes. {@link #size()} and every
 * write first drop the entries whose keys were cleared. Until then, a cleared entry still takes up a slot, but reads,
 * iteration and streams skip it.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class WeakRef2LongHashMap<K> implements Obj2LongMap<K>, Trimmable, Expungeable, KeySemantics.Identity {

    private final ReferenceQueue<Object> queue = new ReferenceQueue<>();

    private Object[] keys;
    private int[] hashes;
    private long[] values;
    private int size;

    /**
     * Creates an empty map.
     */
    public WeakRef2LongHashMap() {
        allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public WeakRef2LongHashMap(int expectedSize) {
        int capacity = Linear.weakCapacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.LONGS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public WeakRef2LongHashMap(Obj2LongMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static int hash(Object key) {
        return Hashing.tag(System.identityHashCode(Objects.requireNonNull(key)));
    }

    private static boolean matches(Object slot, Object key) {
        return ((WeakKey) slot).refersTo(key);
    }

    /**
     * Returns the number of entries, after dropping the entries whose keys were cleared. Keys the garbage collector
     * clears later may still be counted.
     */
    @Override
    public int size() {
        expunge();
        return size;
    }

    @Override
    public long get(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public long getOrDefault(K key, long fallback) {
        int slot = find(key, hash(key));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalLong getOptional(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? OptionalLong.empty() : OptionalLong.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, hash(key)) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(K key, long value) {
        return put(key, value, null);
    }

    private long put(K key, long value, boolean[] present) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            if (present != null) {
                present[0] = true;
            }
            long old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public long putIfAbsent(K key, long value) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public long remove(K key) {
        return remove(key, null);
    }

    private long remove(K key, boolean[] present) {
        expunge();
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        if (present != null) {
            present[0] = true;
        }
        long old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            Arrays.fill(hashes, 0);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        expunge();
        int capacity = Linear.weakCapacityFor(size);
        if (capacity < keys.length) {
            rehash(capacity);
        }
    }

    @Override
    public long addAndGet(K key, long delta) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, key, delta);
        return delta;
    }

    @Override
    public long getAndAdd(K key, long delta) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            long old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, hash, key, delta);
        return 0;
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = update.applyAsLong(values[slot]);
        }
        long value = update.applyAsLong(0);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            long old = values[slot];
            values[slot] = update.applyAsLong(old);
            return old;
        }
        insert(~slot, hash, key, update.applyAsLong(0));
        return 0;
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        long value = mapping.applyAsLong(key);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        expunge();
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsLong(key, values[slot]);
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsLong(values[slot], value);
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        Object[] keys = this.keys;
        long[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && (k = ((WeakKey) k).get()) != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        expunge();
        int before = size;
        for (Obj2LongCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream(keys).map(k -> k == null ? null : (K) ((WeakKey) k).get()).filter(Objects::nonNull);
    }

    @Override
    public LongStream valueStream() {
        Object[] keys = this.keys;
        long[] values = this.values;
        return IntStream.range(0, keys.length)
                .filter(i -> keys[i] != null && ((WeakKey) keys[i]).get() != null)
                .mapToLong(i -> values[i]);
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Long> asMap() {
        return new Obj2LongMapView<>(this, this::putBoxed, this::removeBoxed);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    /**
     * Drops the entry of every key the garbage collector cleared. A reference whose entry was already removed or
     * dropped by a rehash finds no slot.
     */
    @Override
    public void expunge() {
        for (Object ref; (ref = queue.poll()) != null;) {
            Object[] keys = this.keys;
            int mask = keys.length - 1;
            for (int i = ((WeakKey) ref).hash & mask;; i = (i + 1) & mask) {
                Object k = keys[i];
                if (k == ref) {
                    eraseAt(i);
                    break;
                }
                if (k == null) {
                    break;
                }
            }
        }
    }

    private Long putBoxed(K key, long value) {
        boolean[] present = new boolean[1];
        long old = put(key, value, present);
        return present[0] ? old : null;
    }

    private Long removeBoxed(K key) {
        boolean[] present = new boolean[1];
        long old = remove(key, present);
        return present[0] ? old : null;
    }

    private void allocate(int capacity) {
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new long[capacity];
    }

    private int find(Object key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && matches(keys[i], key)) {
                return i;
            }
        }
    }

    private int locate(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && matches(keys[i], key)) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, K key, long value) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = new WeakKey(key, hash, queue);
        hashes[slot] = hash;
        values[slot] = value;
        if (++size > Linear.weakMaxFill(keys.length)) {
            rehash(Linear.lowLoadGrowCapacity(keys.length));
        }
    }

    /**
     * Copies the live entries into a table of {@code capacity} slots and drops the cleared ones.
     */
    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        int[] oldHashes = hashes;
        long[] oldValues = values;
        allocate(capacity);
        Object[] keys = this.keys;
        int mask = capacity - 1;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k == null) {
                continue;
            }
            if (((WeakKey) k).get() == null) {
                size--;
                continue;
            }
            int i = oldHashes[j] & mask;
            while (keys[i] != null) {
                i = (i + 1) & mask;
            }
            keys[i] = k;
            hashes[i] = oldHashes[j];
            values[i] = oldValues[j];
        }
    }

    private void eraseAt(int slot) {
        size--;
        shift(slot, null);
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        long[] values = this.values;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    hashes[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, hashes[pos] & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(k);
            }
            keys[last] = k;
            hashes[last] = hashes[pos];
            values[last] = values[pos];
        }
    }

    /**
     * Walks slots downward. Backward shift only moves entries toward slots this order has already visited, except
     * for entries that wrap from the start of the table to its end. Removal collects those so they are visited last,
     * by key.
     *
     * <p>{@code hasNext} holds the next key strongly until {@code next} takes it, so the collector cannot clear it in
     * between. A removal in between may move that entry into the wrapped ones, so {@code next} scans again.
     */
    private final class Cursor implements Obj2LongCursor<K> {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length;
        private int current = NONE;
        private K currentKey;
        private K pinned;
        private int pinnedSlot = NONE;
        private Object[] wrapped;
        private int wrappedCount;

        @Override
        public boolean hasNext() {
            if (pinned != null || wrappedCount != 0) {
                return true;
            }
            Object[] keys = WeakRef2LongHashMap.this.keys;
            for (int i = pos - 1; i >= 0; i--) {
                Object k = keys[i];
                if (k != null && (pinned = (K) ((WeakKey) k).get()) != null) {
                    pinnedSlot = i;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void next() {
            if (pinnedSlot >= 0) {
                current = pos = pinnedSlot;
                currentKey = pinned;
            } else {
                take();
            }
            pinned = null;
            pinnedSlot = NONE;
        }

        @Override
        public K key() {
            if (current == NONE) {
                throw new IllegalStateException();
            }
            return currentKey;
        }

        @Override
        public long value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(currentKey);
                default -> values[current];
            };
        }

        @Override
        public void value(long value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> values[find(currentKey, hash(currentKey))] = value;
                default -> values[current] = value;
            }
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> eraseAt(find(currentKey, hash(currentKey)));
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
            currentKey = null;
            pinnedSlot = NONE;
        }

        void addWrapped(Object key) {
            Object k = ((WeakKey) key).get();
            if (k == null) {
                return;
            }
            if (wrapped == null) {
                wrapped = new Object[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = k;
        }

        private void take() {
            Object[] keys = WeakRef2LongHashMap.this.keys;
            while (--pos >= 0) {
                Object k = keys[pos];
                if (k != null && (k = ((WeakKey) k).get()) != null) {
                    current = pos;
                    currentKey = (K) k;
                    return;
                }
            }
            if (wrappedCount == 0) {
                throw new NoSuchElementException();
            }
            current = WRAPPED;
            currentKey = (K) wrapped[--wrappedCount];
            wrapped[wrappedCount] = null;
        }

    }

}
