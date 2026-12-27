/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2FloatHashTable;

public final class ImmutableShortDouble2FloatTable implements ShortDouble2FloatTable, Immutable {

    private static final ShortDouble2FloatTable EMPTY = new ImmutableShortDouble2FloatTable(new ShortDouble2FloatHashTable());

    private final ShortDouble2FloatTable delegate;

    private ImmutableShortDouble2FloatTable(ShortDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2FloatTable of() {
        return EMPTY;
    }

    public static ShortDouble2FloatTable copyOf(ShortDouble2FloatTable source) {
        if (source instanceof ImmutableShortDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2FloatHashTable copy = new ShortDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2FloatTable(copy);
    }

    public static ShortDouble2FloatTable wrap(ShortDouble2FloatTable target) {
        if (target instanceof ImmutableShortDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, double column, ShortDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2FloatTableCursor cursor() {
        ShortDouble2FloatTableCursor cursor = delegate.cursor();
        return new ShortDouble2FloatTableCursor() {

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
            public double column() {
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
