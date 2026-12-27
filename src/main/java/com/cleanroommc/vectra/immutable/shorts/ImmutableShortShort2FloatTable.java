/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2FloatHashTable;

public final class ImmutableShortShort2FloatTable implements ShortShort2FloatTable, Immutable {

    private static final ShortShort2FloatTable EMPTY = new ImmutableShortShort2FloatTable(new ShortShort2FloatHashTable());

    private final ShortShort2FloatTable delegate;

    private ImmutableShortShort2FloatTable(ShortShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2FloatTable of() {
        return EMPTY;
    }

    public static ShortShort2FloatTable copyOf(ShortShort2FloatTable source) {
        if (source instanceof ImmutableShortShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2FloatHashTable copy = new ShortShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2FloatTable(copy);
    }

    public static ShortShort2FloatTable wrap(ShortShort2FloatTable target) {
        if (target instanceof ImmutableShortShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, short column, ShortShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2FloatTableCursor cursor() {
        ShortShort2FloatTableCursor cursor = delegate.cursor();
        return new ShortShort2FloatTableCursor() {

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
            public short column() {
                return cursor.column();
            }

            @Override
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
