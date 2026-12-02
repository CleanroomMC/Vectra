/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.text.Suffix2FloatMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2FloatHashMap;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2FloatMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2FloatGramMap implements Suffix2FloatMap {

    private final Obj2FloatHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2FloatGramMap() {
        this(new Obj2FloatHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2FloatGramMap(int expectedSize) {
        this(new Obj2FloatHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2FloatGramMap(Obj2FloatMap<? extends String> map) {
        this(new Obj2FloatHashMap<>(map));
    }

    private Suffix2FloatGramMap(Obj2FloatHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(String key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(String key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(String key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(String key, float value) {
        int size = delegate.size();
        float result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public float putIfAbsent(String key, float value) {
        int size = delegate.size();
        float result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public float remove(String key) {
        int size = delegate.size();
        float result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public float addAndGet(String key, float delta) {
        int size = delegate.size();
        float result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public float getAndAdd(String key, float delta) {
        int size = delegate.size();
        float result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public float updateAndGet(String key, FloatUnaryOperator update) {
        int size = delegate.size();
        float result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public float getAndUpdate(String key, FloatUnaryOperator update) {
        int size = delegate.size();
        float result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public float computeIfAbsent(String key, ToFloatFunction<? super String> mapping) {
        int size = delegate.size();
        float result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public float computeIfPresent(String key, ObjFloatToFloatFunction<? super String> remapping) {
        int size = delegate.size();
        float result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public float merge(String key, float value, FloatBinaryOperator remapping) {
        int size = delegate.size();
        float result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjFloatConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super String> filter) {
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
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2FloatCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Float> asMap() {
        return new Obj2FloatMapView<>(this);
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
    public void forEachContaining(String part, ObjFloatConsumer<? super String> action) {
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
