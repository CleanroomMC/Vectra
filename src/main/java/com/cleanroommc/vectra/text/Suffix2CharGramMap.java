/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.text.Suffix2CharMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2CharHashMap;
import com.cleanroommc.vectra.view.objs.Obj2CharMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2CharMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2CharGramMap implements Suffix2CharMap {

    private final Obj2CharHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2CharGramMap() {
        this(new Obj2CharHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2CharGramMap(int expectedSize) {
        this(new Obj2CharHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2CharGramMap(Obj2CharMap<? extends String> map) {
        this(new Obj2CharHashMap<>(map));
    }

    private Suffix2CharGramMap(Obj2CharHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(String key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(String key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(String key, char value) {
        int size = delegate.size();
        char result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public char putIfAbsent(String key, char value) {
        int size = delegate.size();
        char result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public char remove(String key) {
        int size = delegate.size();
        char result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public char addAndGet(String key, char delta) {
        int size = delegate.size();
        char result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public char getAndAdd(String key, char delta) {
        int size = delegate.size();
        char result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public char updateAndGet(String key, CharUnaryOperator update) {
        int size = delegate.size();
        char result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public char getAndUpdate(String key, CharUnaryOperator update) {
        int size = delegate.size();
        char result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public char computeIfAbsent(String key, ToCharFunction<? super String> mapping) {
        int size = delegate.size();
        char result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public char computeIfPresent(String key, ObjCharToCharFunction<? super String> remapping) {
        int size = delegate.size();
        char result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public char merge(String key, char value, CharBinaryOperator remapping) {
        int size = delegate.size();
        char result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjCharConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super String> filter) {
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
    public Obj2CharCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Character> asMap() {
        return new Obj2CharMapView<>(this);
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
    public void forEachContaining(String part, ObjCharConsumer<? super String> action) {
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
