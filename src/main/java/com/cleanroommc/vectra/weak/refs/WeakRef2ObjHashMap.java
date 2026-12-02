/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.refs;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.lang.ref.ReferenceQueue;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Obj2ObjMap} that holds its keys weakly and compares them by identity, like a
 * {@link java.util.WeakHashMap} keyed by {@code ==} and {@link System#identityHashCode}. Once a key is only weakly
 * reachable, the garbage collector may clear it, and its entry disappears from the map.
 *
 * <p>Values are held strongly. A value that refers to its own key keeps the key reachable, so the entry never goes.
 *
 * <p>Equality and hashing use identity for keys.
 *
 * <p>Open addressing with linear probing and backward shift deletion. Each slot holds a weak reference to its key, the
 * key's cached hash and the value.
 *
 * <p>Reads never modify the table, so threads may read concurrently while nobody writes. {@link #size()} and every
 * write first drop the entries whose keys were cleared, and release their values. Until then, a cleared entry still
 * takes up a slot, but reads, iteration and streams skip it.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class WeakRef2ObjHashMap<K, V> implements Obj2ObjMap<K, V>, Trimmable, Expungeable, KeySemantics.Identity {

    private final ReferenceQueue<Object> queue = new ReferenceQueue<>();

    private Object[] keys;
    private int[] hashes;
    private Object[] values;
    private int size;

    /**
     * Creates an empty map.
     */
    public WeakRef2ObjHashMap() {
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
    public WeakRef2ObjHashMap(int expectedSize) {
        int capacity = Linear.weakCapacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.OBJS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public WeakRef2ObjHashMap(Obj2ObjMap<? extends K, ? extends V> map) {
        this(map.size());
        putAll(map);
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map}, or any key or value in it, is {@code null}
     */
    public WeakRef2ObjHashMap(Map<? extends K, ? extends V> map) {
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
    public V get(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? null : (V) values[slot];
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        int slot = find(key, hash(key));
        return slot < 0 ? fallback : (V) values[slot];
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, hash(key)) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(value);
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            V old = (V) values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(K key, V value) {
        Objects.requireNonNull(value);
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return (V) values[slot];
        }
        insert(~slot, hash, key, value);
        return null;
    }

    @Override
    public V remove(K key) {
        expunge();
        int slot = find(key, hash(key));
        return slot < 0 ? null : eraseAt(slot);
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            Arrays.fill(hashes, 0);
            Arrays.fill(values, null);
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
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return (V) values[slot];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(~slot, hash, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        expunge();
        int slot = find(key, hash(key));
        return slot < 0 ? null : remapAt(slot, remapping.apply(key, (V) values[slot]));
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply(key, (V) values[slot]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(~slot, hash, key, value);
        }
        return value;
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply((V) values[slot], value));
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        Object[] keys = this.keys;
        Object[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && (k = ((WeakKey) k).get()) != null && !action.test((K) k, (V) values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        expunge();
        int before = size;
        for (Obj2ObjCursor<K, V> cursor = cursor(); cursor.hasNext();) {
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
    public Stream<V> valueStream() {
        Object[] keys = this.keys;
        Object[] values = this.values;
        return IntStream.range(0, keys.length)
                .filter(i -> keys[i] != null && ((WeakKey) keys[i]).get() != null)
                .mapToObj(i -> (V) values[i]);
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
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

    private void allocate(int capacity) {
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new Object[capacity];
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

    private void insert(int slot, int hash, K key, V value) {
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
        Object[] oldValues = values;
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

    private V eraseAt(int slot) {
        V old = (V) values[slot];
        size--;
        shift(slot, null);
        return old;
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        Object[] values = this.values;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    hashes[last] = 0;
                    values[last] = null;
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

    private V remapAt(int slot, V value) {
        if (value == null) {
            eraseAt(slot);
        } else {
            values[slot] = value;
        }
        return value;
    }

    /**
     * Walks slots downward. Backward shift only moves entries toward slots this order has already visited, except
     * for entries that wrap from the start of the table to its end. Removal collects those so they are visited last,
     * by key.
     *
     * <p>{@code hasNext} holds the next key strongly until {@code next} takes it, so the collector cannot clear it in
     * between. A removal in between may move that entry into the wrapped ones, so {@code next} scans again.
     */
    private final class Cursor implements Obj2ObjCursor<K, V> {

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
            Object[] keys = WeakRef2ObjHashMap.this.keys;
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
        public V value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(currentKey);
                default -> (V) values[current];
            };
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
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
            Object[] keys = WeakRef2ObjHashMap.this.keys;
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
