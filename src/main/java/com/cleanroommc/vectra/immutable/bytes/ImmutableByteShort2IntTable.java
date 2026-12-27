/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortIntConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2IntHashTable;

public final class ImmutableByteShort2IntTable implements ByteShort2IntTable, Immutable {

    private static final ByteShort2IntTable EMPTY = new ImmutableByteShort2IntTable(new ByteShort2IntHashTable());

    private final ByteShort2IntTable delegate;

    private ImmutableByteShort2IntTable(ByteShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2IntTable of() {
        return EMPTY;
    }

    public static ByteShort2IntTable copyOf(ByteShort2IntTable source) {
        if (source instanceof ImmutableByteShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2IntHashTable copy = new ByteShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2IntTable(copy);
    }

    public static ByteShort2IntTable wrap(ByteShort2IntTable target) {
        if (target instanceof ImmutableByteShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, short column, ByteShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2IntTableCursor cursor() {
        ByteShort2IntTableCursor cursor = delegate.cursor();
        return new ByteShort2IntTableCursor() {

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
