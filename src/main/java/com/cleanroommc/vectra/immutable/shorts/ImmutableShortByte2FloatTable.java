/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2FloatHashTable;

public final class ImmutableShortByte2FloatTable implements ShortByte2FloatTable, Immutable {

    private static final ShortByte2FloatTable EMPTY = new ImmutableShortByte2FloatTable(new ShortByte2FloatHashTable());

    private final ShortByte2FloatTable delegate;

    private ImmutableShortByte2FloatTable(ShortByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2FloatTable of() {
        return EMPTY;
    }

    public static ShortByte2FloatTable copyOf(ShortByte2FloatTable source) {
        if (source instanceof ImmutableShortByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2FloatHashTable copy = new ShortByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2FloatTable(copy);
    }

    public static ShortByte2FloatTable wrap(ShortByte2FloatTable target) {
        if (target instanceof ImmutableShortByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, byte column, ShortByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2FloatTableCursor cursor() {
        ShortByte2FloatTableCursor cursor = delegate.cursor();
        return new ShortByte2FloatTableCursor() {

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
            public byte column() {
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
