/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteFloatConsumer;
import com.cleanroommc.vectra.api.function.LongByteToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2FloatHashTable;

public final class ImmutableLongByte2FloatTable implements LongByte2FloatTable, Immutable {

    private static final LongByte2FloatTable EMPTY = new ImmutableLongByte2FloatTable(new LongByte2FloatHashTable());

    private final LongByte2FloatTable delegate;

    private ImmutableLongByte2FloatTable(LongByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2FloatTable of() {
        return EMPTY;
    }

    public static LongByte2FloatTable copyOf(LongByte2FloatTable source) {
        if (source instanceof ImmutableLongByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2FloatHashTable copy = new LongByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2FloatTable(copy);
    }

    public static LongByte2FloatTable wrap(LongByte2FloatTable target) {
        if (target instanceof ImmutableLongByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, byte column, LongByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2FloatTableCursor cursor() {
        LongByte2FloatTableCursor cursor = delegate.cursor();
        return new LongByte2FloatTableCursor() {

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
