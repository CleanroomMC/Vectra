/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2IntHashTable;

public final class ImmutableByteInt2IntTable implements ByteInt2IntTable, Immutable {

    private static final ByteInt2IntTable EMPTY = new ImmutableByteInt2IntTable(new ByteInt2IntHashTable());

    private final ByteInt2IntTable delegate;

    private ImmutableByteInt2IntTable(ByteInt2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2IntTable of() {
        return EMPTY;
    }

    public static ByteInt2IntTable copyOf(ByteInt2IntTable source) {
        if (source instanceof ImmutableByteInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2IntHashTable copy = new ByteInt2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2IntTable(copy);
    }

    public static ByteInt2IntTable wrap(ByteInt2IntTable target) {
        if (target instanceof ImmutableByteInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, int column, ByteIntToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2IntTableCursor cursor() {
        ByteInt2IntTableCursor cursor = delegate.cursor();
        return new ByteInt2IntTableCursor() {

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
