/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2DoubleHashTable;

public final class ImmutableByteDouble2DoubleTable implements ByteDouble2DoubleTable, Immutable {

    private static final ByteDouble2DoubleTable EMPTY = new ImmutableByteDouble2DoubleTable(new ByteDouble2DoubleHashTable());

    private final ByteDouble2DoubleTable delegate;

    private ImmutableByteDouble2DoubleTable(ByteDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2DoubleTable of() {
        return EMPTY;
    }

    public static ByteDouble2DoubleTable copyOf(ByteDouble2DoubleTable source) {
        if (source instanceof ImmutableByteDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2DoubleHashTable copy = new ByteDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2DoubleTable(copy);
    }

    public static ByteDouble2DoubleTable wrap(ByteDouble2DoubleTable target) {
        if (target instanceof ImmutableByteDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, double column, ByteDoubleToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2DoubleTableCursor cursor() {
        ByteDouble2DoubleTableCursor cursor = delegate.cursor();
        return new ByteDouble2DoubleTableCursor() {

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
            public double column() {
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
