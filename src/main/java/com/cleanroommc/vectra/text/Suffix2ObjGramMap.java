/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.text.Suffix2ObjMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * {@link Suffix2ObjMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 *
 * @param <V> the value type
 */
public final class Suffix2ObjGramMap<V> implements Suffix2ObjMap<V> {

    private final Obj2ObjHashMap<String, V> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2ObjGramMap() {
        this(new Obj2ObjHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2ObjGramMap(int expectedSize) {
        this(new Obj2ObjHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2ObjGramMap(Obj2ObjMap<? extends String, ? extends V> map) {
        this(new Obj2ObjHashMap<>(map));
    }

    private Suffix2ObjGramMap(Obj2ObjHashMap<String, V> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(String key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(String key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(String key, V value) {
        int size = delegate.size();
        V result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public V putIfAbsent(String key, V value) {
        int size = delegate.size();
        V result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public V remove(String key) {
        int size = delegate.size();
        V result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public V computeIfAbsent(String key, Function<? super String, ? extends V> mapping) {
        int size = delegate.size();
        V result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public V computeIfPresent(String key, BiFunction<? super String, ? super V, ? extends V> remapping) {
        int size = delegate.size();
        V result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public V compute(String key, BiFunction<? super String, ? super V, ? extends V> remapping) {
        int size = delegate.size();
        V result = delegate.compute(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public V merge(String key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        int size = delegate.size();
        V result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(BiConsumer<? super String, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super String, ? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BiPredicate<? super String, ? super V> filter) {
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
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ObjCursor<String, V> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, V> asMap() {
        return new Obj2ObjMapView<>(this);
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
    public void forEachContaining(String part, BiConsumer<? super String, ? super V> action) {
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
