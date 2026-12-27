/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2DoubleHashTable;

public final class ImmutableByteLong2DoubleTable implements ByteLong2DoubleTable, Immutable {

    private static final ByteLong2DoubleTable EMPTY = new ImmutableByteLong2DoubleTable(new ByteLong2DoubleHashTable());

    private final ByteLong2DoubleTable delegate;

    private ImmutableByteLong2DoubleTable(ByteLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2DoubleTable of() {
        return EMPTY;
    }

    public static ByteLong2DoubleTable copyOf(ByteLong2DoubleTable source) {
        if (source instanceof ImmutableByteLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2DoubleHashTable copy = new ByteLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2DoubleTable(copy);
    }

    public static ByteLong2DoubleTable wrap(ByteLong2DoubleTable target) {
        if (target instanceof ImmutableByteLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, long column, ByteLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2DoubleTableCursor cursor() {
        ByteLong2DoubleTableCursor cursor = delegate.cursor();
        return new ByteLong2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
