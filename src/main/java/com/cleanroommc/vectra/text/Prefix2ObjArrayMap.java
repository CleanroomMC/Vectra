/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.text.Prefix2ObjMap;
import com.cleanroommc.vectra.internal.PrefixIndex;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * {@link Prefix2ObjMap} over a hash map for exact operations and a sorted array of the keys.
 * A prefix query is one binary search and a walk over the keys that share the prefix.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 *
 * @param <V> the value type
 */
public final class Prefix2ObjArrayMap<V> implements Prefix2ObjMap<V> {

    private final Obj2ObjHashMap<String, V> delegate;
    private final PrefixIndex index;

    /**
     * Creates an empty map.
     */
    public Prefix2ObjArrayMap() {
        this(new Obj2ObjHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Prefix2ObjArrayMap(int expectedSize) {
        this(new Obj2ObjHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Prefix2ObjArrayMap(Obj2ObjMap<? extends String, ? extends V> map) {
        this(new Obj2ObjHashMap<>(map));
    }

    private Prefix2ObjArrayMap(Obj2ObjHashMap<String, V> delegate) {
        this.delegate = delegate;
        this.index = new PrefixIndex(delegate::containsKey);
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
    public void forEachStartingWith(String prefix, BiConsumer<? super String, ? super V> action) {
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
