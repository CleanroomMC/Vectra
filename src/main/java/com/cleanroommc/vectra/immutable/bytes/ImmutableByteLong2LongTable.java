/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongLongConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2LongHashTable;

public final class ImmutableByteLong2LongTable implements ByteLong2LongTable, Immutable {

    private static final ByteLong2LongTable EMPTY = new ImmutableByteLong2LongTable(new ByteLong2LongHashTable());

    private final ByteLong2LongTable delegate;

    private ImmutableByteLong2LongTable(ByteLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2LongTable of() {
        return EMPTY;
    }

    public static ByteLong2LongTable copyOf(ByteLong2LongTable source) {
        if (source instanceof ImmutableByteLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2LongHashTable copy = new ByteLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2LongTable(copy);
    }

    public static ByteLong2LongTable wrap(ByteLong2LongTable target) {
        if (target instanceof ImmutableByteLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, long column, ByteLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2LongTableCursor cursor() {
        ByteLong2LongTableCursor cursor = delegate.cursor();
        return new ByteLong2LongTableCursor() {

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
