/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2ShortHashTable;

public final class ImmutableByteDouble2ShortTable implements ByteDouble2ShortTable, Immutable {

    private static final ByteDouble2ShortTable EMPTY = new ImmutableByteDouble2ShortTable(new ByteDouble2ShortHashTable());

    private final ByteDouble2ShortTable delegate;

    private ImmutableByteDouble2ShortTable(ByteDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2ShortTable of() {
        return EMPTY;
    }

    public static ByteDouble2ShortTable copyOf(ByteDouble2ShortTable source) {
        if (source instanceof ImmutableByteDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2ShortHashTable copy = new ByteDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2ShortTable(copy);
    }

    public static ByteDouble2ShortTable wrap(ByteDouble2ShortTable target) {
        if (target instanceof ImmutableByteDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, double column, ByteDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2ShortTableCursor cursor() {
        ByteDouble2ShortTableCursor cursor = delegate.cursor();
        return new ByteDouble2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
