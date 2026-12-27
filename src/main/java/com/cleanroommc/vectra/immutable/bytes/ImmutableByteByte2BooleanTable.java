/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2BooleanHashTable;

public final class ImmutableByteByte2BooleanTable implements ByteByte2BooleanTable, Immutable {

    private static final ByteByte2BooleanTable EMPTY = new ImmutableByteByte2BooleanTable(new ByteByte2BooleanHashTable());

    private final ByteByte2BooleanTable delegate;

    private ImmutableByteByte2BooleanTable(ByteByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2BooleanTable of() {
        return EMPTY;
    }

    public static ByteByte2BooleanTable copyOf(ByteByte2BooleanTable source) {
        if (source instanceof ImmutableByteByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2BooleanHashTable copy = new ByteByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2BooleanTable(copy);
    }

    public static ByteByte2BooleanTable wrap(ByteByte2BooleanTable target) {
        if (target instanceof ImmutableByteByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, byte column, ByteByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2BooleanTableCursor cursor() {
        ByteByte2BooleanTableCursor cursor = delegate.cursor();
        return new ByteByte2BooleanTableCursor() {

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
            public byte column() {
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
