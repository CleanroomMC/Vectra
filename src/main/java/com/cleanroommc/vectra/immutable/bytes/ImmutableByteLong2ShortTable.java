/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongShortConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2ShortHashTable;

public final class ImmutableByteLong2ShortTable implements ByteLong2ShortTable, Immutable {

    private static final ByteLong2ShortTable EMPTY = new ImmutableByteLong2ShortTable(new ByteLong2ShortHashTable());

    private final ByteLong2ShortTable delegate;

    private ImmutableByteLong2ShortTable(ByteLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2ShortTable of() {
        return EMPTY;
    }

    public static ByteLong2ShortTable copyOf(ByteLong2ShortTable source) {
        if (source instanceof ImmutableByteLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2ShortHashTable copy = new ByteLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2ShortTable(copy);
    }

    public static ByteLong2ShortTable wrap(ByteLong2ShortTable target) {
        if (target instanceof ImmutableByteLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, long column, ByteLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2ShortTableCursor cursor() {
        ByteLong2ShortTableCursor cursor = delegate.cursor();
        return new ByteLong2ShortTableCursor() {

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
