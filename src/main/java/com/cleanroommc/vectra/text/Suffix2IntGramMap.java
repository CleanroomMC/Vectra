/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.text.Suffix2IntMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2IntMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2IntGramMap implements Suffix2IntMap {

    private final Obj2IntHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2IntGramMap() {
        this(new Obj2IntHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2IntGramMap(int expectedSize) {
        this(new Obj2IntHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2IntGramMap(Obj2IntMap<? extends String> map) {
        this(new Obj2IntHashMap<>(map));
    }

    private Suffix2IntGramMap(Obj2IntHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(String key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(String key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(String key, int value) {
        int size = delegate.size();
        int result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public int putIfAbsent(String key, int value) {
        int size = delegate.size();
        int result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public int remove(String key) {
        int size = delegate.size();
        int result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public int addAndGet(String key, int delta) {
        int size = delegate.size();
        int result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public int getAndAdd(String key, int delta) {
        int size = delegate.size();
        int result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public int updateAndGet(String key, IntUnaryOperator update) {
        int size = delegate.size();
        int result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public int getAndUpdate(String key, IntUnaryOperator update) {
        int size = delegate.size();
        int result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public int computeIfAbsent(String key, ToIntFunction<? super String> mapping) {
        int size = delegate.size();
        int result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public int computeIfPresent(String key, ObjIntToIntFunction<? super String> remapping) {
        int size = delegate.size();
        int result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public int merge(String key, int value, IntBinaryOperator remapping) {
        int size = delegate.size();
        int result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjIntConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super String> filter) {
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
    public Obj2IntCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Integer> asMap() {
        return new Obj2IntMapView<>(this);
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
    public void forEachContaining(String part, ObjIntConsumer<? super String> action) {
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
