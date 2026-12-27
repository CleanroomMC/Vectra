/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.text.Prefix2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2LongArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2LongMap implements Prefix2LongMap, Immutable {

    private static final Prefix2LongMap EMPTY = new ImmutablePrefix2LongMap(new Prefix2LongArrayMap());

    private final Prefix2LongMap delegate;

    private ImmutablePrefix2LongMap(Prefix2LongMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2LongMap of() {
        return EMPTY;
    }

    public static Prefix2LongMap copyOf(Obj2LongMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2LongMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2LongMap(new Prefix2LongArrayMap(source));
    }

    public static Prefix2LongMap wrap(Prefix2LongMap target) {
        if (target instanceof ImmutablePrefix2LongMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2LongMap(target);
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
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(String key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2LongMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(String key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(String key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(String key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(String key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(String key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(String key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(String key, ToLongFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(String key, ObjLongToLongFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(String key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
        Obj2LongCursor<String> cursor = delegate.cursor();
        return new Obj2LongCursor<>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public String key() {
                return cursor.key();
            }

            @Override
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return delegate.anyStartsWith(prefix);
    }

    @Override
    public int countStartingWith(String prefix) {
        return delegate.countStartingWith(prefix);
    }

    @Override
    public void forEachStartingWith(String prefix, ObjLongConsumer<? super String> action) {
        delegate.forEachStartingWith(prefix, action);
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

}
