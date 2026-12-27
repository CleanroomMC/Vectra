/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2BooleanHashTable;

public final class ImmutableByteShort2BooleanTable implements ByteShort2BooleanTable, Immutable {

    private static final ByteShort2BooleanTable EMPTY = new ImmutableByteShort2BooleanTable(new ByteShort2BooleanHashTable());

    private final ByteShort2BooleanTable delegate;

    private ImmutableByteShort2BooleanTable(ByteShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2BooleanTable of() {
        return EMPTY;
    }

    public static ByteShort2BooleanTable copyOf(ByteShort2BooleanTable source) {
        if (source instanceof ImmutableByteShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2BooleanHashTable copy = new ByteShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2BooleanTable(copy);
    }

    public static ByteShort2BooleanTable wrap(ByteShort2BooleanTable target) {
        if (target instanceof ImmutableByteShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, short column, ByteShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2BooleanTableCursor cursor() {
        ByteShort2BooleanTableCursor cursor = delegate.cursor();
        return new ByteShort2BooleanTableCursor() {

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
            public short column() {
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
