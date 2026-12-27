/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2LongHashTable;

public final class ImmutableByteDouble2LongTable implements ByteDouble2LongTable, Immutable {

    private static final ByteDouble2LongTable EMPTY = new ImmutableByteDouble2LongTable(new ByteDouble2LongHashTable());

    private final ByteDouble2LongTable delegate;

    private ImmutableByteDouble2LongTable(ByteDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2LongTable of() {
        return EMPTY;
    }

    public static ByteDouble2LongTable copyOf(ByteDouble2LongTable source) {
        if (source instanceof ImmutableByteDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2LongHashTable copy = new ByteDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2LongTable(copy);
    }

    public static ByteDouble2LongTable wrap(ByteDouble2LongTable target) {
        if (target instanceof ImmutableByteDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, double column, ByteDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2LongTableCursor cursor() {
        ByteDouble2LongTableCursor cursor = delegate.cursor();
        return new ByteDouble2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
