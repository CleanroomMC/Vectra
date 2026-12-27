/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjCharConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2CharHashTable;

public final class ImmutableByteObj2CharTable<C> implements ByteObj2CharTable<C>, Immutable {

    private static final ByteObj2CharTable<?> EMPTY = new ImmutableByteObj2CharTable<>(new ByteObj2CharHashTable<>());

    private final ByteObj2CharTable<C> delegate;

    private ImmutableByteObj2CharTable(ByteObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2CharTable<C> of() {
        return (ByteObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2CharTable<C> copyOf(ByteObj2CharTable<C> source) {
        if (source instanceof ImmutableByteObj2CharTable<?> immutable) {
            return (ByteObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2CharHashTable<C> copy = new ByteObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2CharTable<>(copy);
    }

    public static <C> ByteObj2CharTable<C> wrap(ByteObj2CharTable<C> target) {
        if (target instanceof ImmutableByteObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, C column, ByteObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2CharTableCursor<C> cursor() {
        ByteObj2CharTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2CharTableCursor<>() {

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
            public byte row() {
                return cursor.row();
            }

            @Override
            public C column() {
                return cursor.column();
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
