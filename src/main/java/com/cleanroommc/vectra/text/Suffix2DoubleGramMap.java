/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.text.Suffix2DoubleMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2DoubleHashMap;
import com.cleanroommc.vectra.view.objs.Obj2DoubleMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2DoubleMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2DoubleGramMap implements Suffix2DoubleMap {

    private final Obj2DoubleHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2DoubleGramMap() {
        this(new Obj2DoubleHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2DoubleGramMap(int expectedSize) {
        this(new Obj2DoubleHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2DoubleGramMap(Obj2DoubleMap<? extends String> map) {
        this(new Obj2DoubleHashMap<>(map));
    }

    private Suffix2DoubleGramMap(Obj2DoubleHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(String key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(String key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(String key, double value) {
        int size = delegate.size();
        double result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public double putIfAbsent(String key, double value) {
        int size = delegate.size();
        double result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public double remove(String key) {
        int size = delegate.size();
        double result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public double addAndGet(String key, double delta) {
        int size = delegate.size();
        double result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public double getAndAdd(String key, double delta) {
        int size = delegate.size();
        double result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public double updateAndGet(String key, DoubleUnaryOperator update) {
        int size = delegate.size();
        double result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public double getAndUpdate(String key, DoubleUnaryOperator update) {
        int size = delegate.size();
        double result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public double computeIfAbsent(String key, ToDoubleFunction<? super String> mapping) {
        int size = delegate.size();
        double result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public double computeIfPresent(String key, ObjDoubleToDoubleFunction<? super String> remapping) {
        int size = delegate.size();
        double result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public double merge(String key, double value, DoubleBinaryOperator remapping) {
        int size = delegate.size();
        double result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super String> filter) {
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
    public Obj2DoubleCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Double> asMap() {
        return new Obj2DoubleMapView<>(this);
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
    public void forEachContaining(String part, ObjDoubleConsumer<? super String> action) {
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
