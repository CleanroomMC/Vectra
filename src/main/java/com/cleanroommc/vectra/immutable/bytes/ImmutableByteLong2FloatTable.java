/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2FloatHashTable;

public final class ImmutableByteLong2FloatTable implements ByteLong2FloatTable, Immutable {

    private static final ByteLong2FloatTable EMPTY = new ImmutableByteLong2FloatTable(new ByteLong2FloatHashTable());

    private final ByteLong2FloatTable delegate;

    private ImmutableByteLong2FloatTable(ByteLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2FloatTable of() {
        return EMPTY;
    }

    public static ByteLong2FloatTable copyOf(ByteLong2FloatTable source) {
        if (source instanceof ImmutableByteLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2FloatHashTable copy = new ByteLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2FloatTable(copy);
    }

    public static ByteLong2FloatTable wrap(ByteLong2FloatTable target) {
        if (target instanceof ImmutableByteLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, long column, ByteLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2FloatTableCursor cursor() {
        ByteLong2FloatTableCursor cursor = delegate.cursor();
        return new ByteLong2FloatTableCursor() {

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
            public long column() {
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
