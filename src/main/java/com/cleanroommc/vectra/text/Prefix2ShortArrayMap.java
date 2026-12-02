/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.text.Prefix2ShortMap;
import com.cleanroommc.vectra.internal.PrefixIndex;
import com.cleanroommc.vectra.map.objs.Obj2ShortHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ShortMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Prefix2ShortMap} over a hash map for exact operations and a sorted array of the keys.
 * A prefix query is one binary search and a walk over the keys that share the prefix.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Prefix2ShortArrayMap implements Prefix2ShortMap {

    private final Obj2ShortHashMap<String> delegate;
    private final PrefixIndex index;

    /**
     * Creates an empty map.
     */
    public Prefix2ShortArrayMap() {
        this(new Obj2ShortHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Prefix2ShortArrayMap(int expectedSize) {
        this(new Obj2ShortHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Prefix2ShortArrayMap(Obj2ShortMap<? extends String> map) {
        this(new Obj2ShortHashMap<>(map));
    }

    private Prefix2ShortArrayMap(Obj2ShortHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new PrefixIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(String key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(String key, short fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(String key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(String key, short value) {
        int size = delegate.size();
        short result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public short putIfAbsent(String key, short value) {
        int size = delegate.size();
        short result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public short remove(String key) {
        int size = delegate.size();
        short result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public short addAndGet(String key, short delta) {
        int size = delegate.size();
        short result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public short getAndAdd(String key, short delta) {
        int size = delegate.size();
        short result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public short updateAndGet(String key, ShortUnaryOperator update) {
        int size = delegate.size();
        short result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public short getAndUpdate(String key, ShortUnaryOperator update) {
        int size = delegate.size();
        short result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public short computeIfAbsent(String key, ToShortFunction<? super String> mapping) {
        int size = delegate.size();
        short result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public short computeIfPresent(String key, ObjShortToShortFunction<? super String> remapping) {
        int size = delegate.size();
        short result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public short merge(String key, short value, ShortBinaryOperator remapping) {
        int size = delegate.size();
        short result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjShortConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super String> filter) {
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
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ShortCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Short> asMap() {
        return new Obj2ShortMapView<>(this);
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return !index.forEach(prefix, key -> false);
    }

    @Override
    public int countStartingWith(String prefix) {
        int[] count = { 0 };
        index.forEach(prefix, key -> {
            count[0]++;
            return true;
        });
        return count[0];
    }

    @Override
    public void forEachStartingWith(String prefix, ObjShortConsumer<? super String> action) {
        index.forEach(prefix, key -> {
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
