/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2BooleanHashTable;

public final class ImmutableByteInt2BooleanTable implements ByteInt2BooleanTable, Immutable {

    private static final ByteInt2BooleanTable EMPTY = new ImmutableByteInt2BooleanTable(new ByteInt2BooleanHashTable());

    private final ByteInt2BooleanTable delegate;

    private ImmutableByteInt2BooleanTable(ByteInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2BooleanTable of() {
        return EMPTY;
    }

    public static ByteInt2BooleanTable copyOf(ByteInt2BooleanTable source) {
        if (source instanceof ImmutableByteInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2BooleanHashTable copy = new ByteInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2BooleanTable(copy);
    }

    public static ByteInt2BooleanTable wrap(ByteInt2BooleanTable target) {
        if (target instanceof ImmutableByteInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, int column, ByteIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2BooleanTableCursor cursor() {
        ByteInt2BooleanTableCursor cursor = delegate.cursor();
        return new ByteInt2BooleanTableCursor() {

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
            public int column() {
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
