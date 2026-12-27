/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.text.Prefix2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2CharArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2CharMap implements Prefix2CharMap, Immutable {

    private static final Prefix2CharMap EMPTY = new ImmutablePrefix2CharMap(new Prefix2CharArrayMap());

    private final Prefix2CharMap delegate;

    private ImmutablePrefix2CharMap(Prefix2CharMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2CharMap of() {
        return EMPTY;
    }

    public static Prefix2CharMap copyOf(Obj2CharMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2CharMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2CharMap(new Prefix2CharArrayMap(source));
    }

    public static Prefix2CharMap wrap(Prefix2CharMap target) {
        if (target instanceof ImmutablePrefix2CharMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2CharMap(target);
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
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(String key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2CharMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(String key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(String key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(String key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(String key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(String key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(String key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(String key, ToCharFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(String key, ObjCharToCharFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(String key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
        Obj2CharCursor<String> cursor = delegate.cursor();
        return new Obj2CharCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Character> asMap() {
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
    public void forEachStartingWith(String prefix, ObjCharConsumer<? super String> action) {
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
