/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatShortConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2ShortHashTable;

public final class ImmutableByteFloat2ShortTable implements ByteFloat2ShortTable, Immutable {

    private static final ByteFloat2ShortTable EMPTY = new ImmutableByteFloat2ShortTable(new ByteFloat2ShortHashTable());

    private final ByteFloat2ShortTable delegate;

    private ImmutableByteFloat2ShortTable(ByteFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2ShortTable of() {
        return EMPTY;
    }

    public static ByteFloat2ShortTable copyOf(ByteFloat2ShortTable source) {
        if (source instanceof ImmutableByteFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2ShortHashTable copy = new ByteFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2ShortTable(copy);
    }

    public static ByteFloat2ShortTable wrap(ByteFloat2ShortTable target) {
        if (target instanceof ImmutableByteFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, float column, ByteFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2ShortTableCursor cursor() {
        ByteFloat2ShortTableCursor cursor = delegate.cursor();
        return new ByteFloat2ShortTableCursor() {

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
            public float column() {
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
