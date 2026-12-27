/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2IntHashTable;

public final class ImmutableByteByte2IntTable implements ByteByte2IntTable, Immutable {

    private static final ByteByte2IntTable EMPTY = new ImmutableByteByte2IntTable(new ByteByte2IntHashTable());

    private final ByteByte2IntTable delegate;

    private ImmutableByteByte2IntTable(ByteByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2IntTable of() {
        return EMPTY;
    }

    public static ByteByte2IntTable copyOf(ByteByte2IntTable source) {
        if (source instanceof ImmutableByteByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2IntHashTable copy = new ByteByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2IntTable(copy);
    }

    public static ByteByte2IntTable wrap(ByteByte2IntTable target) {
        if (target instanceof ImmutableByteByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, byte column, ByteByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2IntTableCursor cursor() {
        ByteByte2IntTableCursor cursor = delegate.cursor();
        return new ByteByte2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
