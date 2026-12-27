/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2BooleanHashTable;

public final class ImmutableByteFloat2BooleanTable implements ByteFloat2BooleanTable, Immutable {

    private static final ByteFloat2BooleanTable EMPTY = new ImmutableByteFloat2BooleanTable(new ByteFloat2BooleanHashTable());

    private final ByteFloat2BooleanTable delegate;

    private ImmutableByteFloat2BooleanTable(ByteFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2BooleanTable of() {
        return EMPTY;
    }

    public static ByteFloat2BooleanTable copyOf(ByteFloat2BooleanTable source) {
        if (source instanceof ImmutableByteFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2BooleanHashTable copy = new ByteFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2BooleanTable(copy);
    }

    public static ByteFloat2BooleanTable wrap(ByteFloat2BooleanTable target) {
        if (target instanceof ImmutableByteFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, float column, ByteFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2BooleanTableCursor cursor() {
        ByteFloat2BooleanTableCursor cursor = delegate.cursor();
        return new ByteFloat2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
