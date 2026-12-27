/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2FloatHashTable;

public final class ImmutableShortFloat2FloatTable implements ShortFloat2FloatTable, Immutable {

    private static final ShortFloat2FloatTable EMPTY = new ImmutableShortFloat2FloatTable(new ShortFloat2FloatHashTable());

    private final ShortFloat2FloatTable delegate;

    private ImmutableShortFloat2FloatTable(ShortFloat2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2FloatTable of() {
        return EMPTY;
    }

    public static ShortFloat2FloatTable copyOf(ShortFloat2FloatTable source) {
        if (source instanceof ImmutableShortFloat2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2FloatHashTable copy = new ShortFloat2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2FloatTable(copy);
    }

    public static ShortFloat2FloatTable wrap(ShortFloat2FloatTable target) {
        if (target instanceof ImmutableShortFloat2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, float column, ShortFloatToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2FloatTableCursor cursor() {
        ShortFloat2FloatTableCursor cursor = delegate.cursor();
        return new ShortFloat2FloatTableCursor() {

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
            public float column() {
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
