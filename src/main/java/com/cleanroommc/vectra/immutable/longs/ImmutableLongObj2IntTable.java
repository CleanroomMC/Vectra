/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjIntConsumer;
import com.cleanroommc.vectra.api.function.LongObjToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2IntHashTable;

public final class ImmutableLongObj2IntTable<C> implements LongObj2IntTable<C>, Immutable {

    private static final LongObj2IntTable<?> EMPTY = new ImmutableLongObj2IntTable<>(new LongObj2IntHashTable<>());

    private final LongObj2IntTable<C> delegate;

    private ImmutableLongObj2IntTable(LongObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2IntTable<C> of() {
        return (LongObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2IntTable<C> copyOf(LongObj2IntTable<C> source) {
        if (source instanceof ImmutableLongObj2IntTable<?> immutable) {
            return (LongObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2IntHashTable<C> copy = new LongObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2IntTable<>(copy);
    }

    public static <C> LongObj2IntTable<C> wrap(LongObj2IntTable<C> target) {
        if (target instanceof ImmutableLongObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, C column, LongObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2IntTableCursor<C> cursor() {
        LongObj2IntTableCursor<C> cursor = delegate.cursor();
        return new LongObj2IntTableCursor<>() {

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
            public long row() {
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
