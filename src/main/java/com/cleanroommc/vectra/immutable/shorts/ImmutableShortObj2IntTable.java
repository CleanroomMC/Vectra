/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjIntConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2IntHashTable;

public final class ImmutableShortObj2IntTable<C> implements ShortObj2IntTable<C>, Immutable {

    private static final ShortObj2IntTable<?> EMPTY = new ImmutableShortObj2IntTable<>(new ShortObj2IntHashTable<>());

    private final ShortObj2IntTable<C> delegate;

    private ImmutableShortObj2IntTable(ShortObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2IntTable<C> of() {
        return (ShortObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2IntTable<C> copyOf(ShortObj2IntTable<C> source) {
        if (source instanceof ImmutableShortObj2IntTable<?> immutable) {
            return (ShortObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2IntHashTable<C> copy = new ShortObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2IntTable<>(copy);
    }

    public static <C> ShortObj2IntTable<C> wrap(ShortObj2IntTable<C> target) {
        if (target instanceof ImmutableShortObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, C column, ShortObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2IntTableCursor<C> cursor() {
        ShortObj2IntTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2IntTableCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
