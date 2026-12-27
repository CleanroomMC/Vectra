/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjCharConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2CharHashTable;

public final class ImmutableShortObj2CharTable<C> implements ShortObj2CharTable<C>, Immutable {

    private static final ShortObj2CharTable<?> EMPTY = new ImmutableShortObj2CharTable<>(new ShortObj2CharHashTable<>());

    private final ShortObj2CharTable<C> delegate;

    private ImmutableShortObj2CharTable(ShortObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2CharTable<C> of() {
        return (ShortObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2CharTable<C> copyOf(ShortObj2CharTable<C> source) {
        if (source instanceof ImmutableShortObj2CharTable<?> immutable) {
            return (ShortObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2CharHashTable<C> copy = new ShortObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2CharTable<>(copy);
    }

    public static <C> ShortObj2CharTable<C> wrap(ShortObj2CharTable<C> target) {
        if (target instanceof ImmutableShortObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, C column, ShortObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2CharTableCursor<C> cursor() {
        ShortObj2CharTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2CharTableCursor<>() {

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
            public short row() {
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
