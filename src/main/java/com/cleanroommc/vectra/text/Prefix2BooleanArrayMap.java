/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.text.Prefix2BooleanMap;
import com.cleanroommc.vectra.internal.PrefixIndex;
import com.cleanroommc.vectra.map.objs.Obj2BooleanHashMap;
import com.cleanroommc.vectra.view.objs.Obj2BooleanMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Prefix2BooleanMap} over a hash map for exact operations and a sorted array of the keys.
 * A prefix query is one binary search and a walk over the keys that share the prefix.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Prefix2BooleanArrayMap implements Prefix2BooleanMap {

    private final Obj2BooleanHashMap<String> delegate;
    private final PrefixIndex index;

    /**
     * Creates an empty map.
     */
    public Prefix2BooleanArrayMap() {
        this(new Obj2BooleanHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Prefix2BooleanArrayMap(int expectedSize) {
        this(new Obj2BooleanHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Prefix2BooleanArrayMap(Obj2BooleanMap<? extends String> map) {
        this(new Obj2BooleanHashMap<>(map));
    }

    private Prefix2BooleanArrayMap(Obj2BooleanHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new PrefixIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(String key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(String key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(String key, boolean value) {
        int size = delegate.size();
        boolean result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public boolean putIfAbsent(String key, boolean value) {
        int size = delegate.size();
        boolean result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public boolean remove(String key) {
        int size = delegate.size();
        boolean result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public boolean updateAndGet(String key, BooleanUnaryOperator update) {
        int size = delegate.size();
        boolean result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public boolean getAndUpdate(String key, BooleanUnaryOperator update) {
        int size = delegate.size();
        boolean result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public boolean computeIfAbsent(String key, ToBooleanFunction<? super String> mapping) {
        int size = delegate.size();
        boolean result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public boolean computeIfPresent(String key, ObjBooleanToBooleanFunction<? super String> remapping) {
        int size = delegate.size();
        boolean result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public boolean merge(String key, boolean value, BooleanBinaryOperator remapping) {
        int size = delegate.size();
        boolean result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super String> filter) {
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
    public Obj2BooleanCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Boolean> asMap() {
        return new Obj2BooleanMapView<>(this);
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
    public void forEachStartingWith(String prefix, ObjBooleanConsumer<? super String> action) {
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
