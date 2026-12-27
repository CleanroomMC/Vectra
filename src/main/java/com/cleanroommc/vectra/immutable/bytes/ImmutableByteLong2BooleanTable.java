/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2BooleanHashTable;

public final class ImmutableByteLong2BooleanTable implements ByteLong2BooleanTable, Immutable {

    private static final ByteLong2BooleanTable EMPTY = new ImmutableByteLong2BooleanTable(new ByteLong2BooleanHashTable());

    private final ByteLong2BooleanTable delegate;

    private ImmutableByteLong2BooleanTable(ByteLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2BooleanTable of() {
        return EMPTY;
    }

    public static ByteLong2BooleanTable copyOf(ByteLong2BooleanTable source) {
        if (source instanceof ImmutableByteLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2BooleanHashTable copy = new ByteLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2BooleanTable(copy);
    }

    public static ByteLong2BooleanTable wrap(ByteLong2BooleanTable target) {
        if (target instanceof ImmutableByteLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, long column, ByteLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2BooleanTableCursor cursor() {
        ByteLong2BooleanTableCursor cursor = delegate.cursor();
        return new ByteLong2BooleanTableCursor() {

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
