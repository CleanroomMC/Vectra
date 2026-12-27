/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatIntConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2IntHashTable;

public final class ImmutableByteFloat2IntTable implements ByteFloat2IntTable, Immutable {

    private static final ByteFloat2IntTable EMPTY = new ImmutableByteFloat2IntTable(new ByteFloat2IntHashTable());

    private final ByteFloat2IntTable delegate;

    private ImmutableByteFloat2IntTable(ByteFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2IntTable of() {
        return EMPTY;
    }

    public static ByteFloat2IntTable copyOf(ByteFloat2IntTable source) {
        if (source instanceof ImmutableByteFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2IntHashTable copy = new ByteFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2IntTable(copy);
    }

    public static ByteFloat2IntTable wrap(ByteFloat2IntTable target) {
        if (target instanceof ImmutableByteFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, float column, ByteFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2IntTableCursor cursor() {
        ByteFloat2IntTableCursor cursor = delegate.cursor();
        return new ByteFloat2IntTableCursor() {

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
