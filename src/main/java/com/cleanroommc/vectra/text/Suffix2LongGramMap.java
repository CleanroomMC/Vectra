/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.text.Suffix2LongMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2LongMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2LongGramMap implements Suffix2LongMap {

    private final Obj2LongHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2LongGramMap() {
        this(new Obj2LongHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2LongGramMap(int expectedSize) {
        this(new Obj2LongHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2LongGramMap(Obj2LongMap<? extends String> map) {
        this(new Obj2LongHashMap<>(map));
    }

    private Suffix2LongGramMap(Obj2LongHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(String key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(String key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(String key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(String key, long value) {
        int size = delegate.size();
        long result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public long putIfAbsent(String key, long value) {
        int size = delegate.size();
        long result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public long remove(String key) {
        int size = delegate.size();
        long result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public long addAndGet(String key, long delta) {
        int size = delegate.size();
        long result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public long getAndAdd(String key, long delta) {
        int size = delegate.size();
        long result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public long updateAndGet(String key, LongUnaryOperator update) {
        int size = delegate.size();
        long result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public long getAndUpdate(String key, LongUnaryOperator update) {
        int size = delegate.size();
        long result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public long computeIfAbsent(String key, ToLongFunction<? super String> mapping) {
        int size = delegate.size();
        long result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public long computeIfPresent(String key, ObjLongToLongFunction<? super String> remapping) {
        int size = delegate.size();
        long result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public long merge(String key, long value, LongBinaryOperator remapping) {
        int size = delegate.size();
        long result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjLongConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super String> filter) {
        int size = delegate.size();
        boolean result = delegate.removeIf(filter);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public Stream<String> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2LongCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Long> asMap() {
        return new Obj2LongMapView<>(this);
    }

    @Override
    public boolean anyContains(String part) {
        return !index.forEach(part, key -> false);
    }

    @Override
    public int countContaining(String part) {
        int[] count = { 0 };
        index.forEach(part, key -> {
            count[0]++;
            return true;
        });
        return count[0];
    }

    @Override
    public void forEachContaining(String part, ObjLongConsumer<? super String> action) {
        index.forEach(part, key -> {
            action.accept(key, delegate.get(key));
            return true;
        });
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

    private void sync(int size, String key) {
        int now = delegate.size();
        if (now > size) {
            index.added(key);
        } else if (now < size) {
            index.removed(size - now);
        }
    }

}
