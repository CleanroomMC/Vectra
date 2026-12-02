/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.text.Suffix2ByteMap;
import com.cleanroommc.vectra.internal.SubstringIndex;
import com.cleanroommc.vectra.map.objs.Obj2ByteHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ByteMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Suffix2ByteMap} over a hash map for exact operations and posting lists of every 1, 2 and 3-character gram
 * of the keys. A substring query reads one list, or intersects the lists of its trigrams.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class Suffix2ByteGramMap implements Suffix2ByteMap {

    private final Obj2ByteHashMap<String> delegate;
    private final SubstringIndex index;

    /**
     * Creates an empty map.
     */
    public Suffix2ByteGramMap() {
        this(new Obj2ByteHashMap<>());
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before its hash table resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Suffix2ByteGramMap(int expectedSize) {
        this(new Obj2ByteHashMap<>(expectedSize));
    }

    /**
     * Creates a map holding the entries of {@code map}.
     *
     * @param map the entries to copy
     */
    public Suffix2ByteGramMap(Obj2ByteMap<? extends String> map) {
        this(new Obj2ByteHashMap<>(map));
    }

    private Suffix2ByteGramMap(Obj2ByteHashMap<String> delegate) {
        this.delegate = delegate;
        this.index = new SubstringIndex(delegate::containsKey);
        delegate.forEach((key, value) -> index.added(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(String key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(String key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(String key, byte value) {
        int size = delegate.size();
        byte result = delegate.put(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public byte putIfAbsent(String key, byte value) {
        int size = delegate.size();
        byte result = delegate.putIfAbsent(key, value);
        sync(size, key);
        return result;
    }

    @Override
    public byte remove(String key) {
        int size = delegate.size();
        byte result = delegate.remove(key);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public byte addAndGet(String key, byte delta) {
        int size = delegate.size();
        byte result = delegate.addAndGet(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public byte getAndAdd(String key, byte delta) {
        int size = delegate.size();
        byte result = delegate.getAndAdd(key, delta);
        sync(size, key);
        return result;
    }

    @Override
    public byte updateAndGet(String key, ByteUnaryOperator update) {
        int size = delegate.size();
        byte result = delegate.updateAndGet(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public byte getAndUpdate(String key, ByteUnaryOperator update) {
        int size = delegate.size();
        byte result = delegate.getAndUpdate(key, update);
        sync(size, key);
        return result;
    }

    @Override
    public byte computeIfAbsent(String key, ToByteFunction<? super String> mapping) {
        int size = delegate.size();
        byte result = delegate.computeIfAbsent(key, mapping);
        sync(size, key);
        return result;
    }

    @Override
    public byte computeIfPresent(String key, ObjByteToByteFunction<? super String> remapping) {
        int size = delegate.size();
        byte result = delegate.computeIfPresent(key, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public byte merge(String key, byte value, ByteBinaryOperator remapping) {
        int size = delegate.size();
        byte result = delegate.merge(key, value, remapping);
        sync(size, key);
        return result;
    }

    @Override
    public void forEach(ObjByteConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super String> filter) {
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
    public Obj2ByteCursor<String> cursor() {
        return delegate.cursor();
    }

    @Override
    public Map<String, Byte> asMap() {
        return new Obj2ByteMapView<>(this);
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
    public void forEachContaining(String part, ObjByteConsumer<? super String> action) {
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
