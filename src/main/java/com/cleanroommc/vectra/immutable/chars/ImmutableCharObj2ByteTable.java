/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjByteConsumer;
import com.cleanroommc.vectra.api.function.CharObjToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2ByteHashTable;

public final class ImmutableCharObj2ByteTable<C> implements CharObj2ByteTable<C>, Immutable {

    private static final CharObj2ByteTable<?> EMPTY = new ImmutableCharObj2ByteTable<>(new CharObj2ByteHashTable<>());

    private final CharObj2ByteTable<C> delegate;

    private ImmutableCharObj2ByteTable(CharObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2ByteTable<C> of() {
        return (CharObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2ByteTable<C> copyOf(CharObj2ByteTable<C> source) {
        if (source instanceof ImmutableCharObj2ByteTable<?> immutable) {
            return (CharObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2ByteHashTable<C> copy = new CharObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2ByteTable<>(copy);
    }

    public static <C> CharObj2ByteTable<C> wrap(CharObj2ByteTable<C> target) {
        if (target instanceof ImmutableCharObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, C column, CharObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2ByteTableCursor<C> cursor() {
        CharObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new CharObj2ByteTableCursor<>() {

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
            public char row() {
                return cursor.row();
            }

            @Override
            public C column() {
                return cursor.column();
            }

            @Override
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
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
