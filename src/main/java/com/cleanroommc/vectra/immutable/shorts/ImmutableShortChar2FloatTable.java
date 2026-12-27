/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2FloatHashTable;

public final class ImmutableShortChar2FloatTable implements ShortChar2FloatTable, Immutable {

    private static final ShortChar2FloatTable EMPTY = new ImmutableShortChar2FloatTable(new ShortChar2FloatHashTable());

    private final ShortChar2FloatTable delegate;

    private ImmutableShortChar2FloatTable(ShortChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2FloatTable of() {
        return EMPTY;
    }

    public static ShortChar2FloatTable copyOf(ShortChar2FloatTable source) {
        if (source instanceof ImmutableShortChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2FloatHashTable copy = new ShortChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2FloatTable(copy);
    }

    public static ShortChar2FloatTable wrap(ShortChar2FloatTable target) {
        if (target instanceof ImmutableShortChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, char column, ShortCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2FloatTableCursor cursor() {
        ShortChar2FloatTableCursor cursor = delegate.cursor();
        return new ShortChar2FloatTableCursor() {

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
            public char column() {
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
