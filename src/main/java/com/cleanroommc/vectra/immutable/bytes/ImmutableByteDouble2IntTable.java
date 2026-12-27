/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2IntHashTable;

public final class ImmutableByteDouble2IntTable implements ByteDouble2IntTable, Immutable {

    private static final ByteDouble2IntTable EMPTY = new ImmutableByteDouble2IntTable(new ByteDouble2IntHashTable());

    private final ByteDouble2IntTable delegate;

    private ImmutableByteDouble2IntTable(ByteDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2IntTable of() {
        return EMPTY;
    }

    public static ByteDouble2IntTable copyOf(ByteDouble2IntTable source) {
        if (source instanceof ImmutableByteDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2IntHashTable copy = new ByteDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2IntTable(copy);
    }

    public static ByteDouble2IntTable wrap(ByteDouble2IntTable target) {
        if (target instanceof ImmutableByteDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, double column, ByteDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2IntTableCursor cursor() {
        ByteDouble2IntTableCursor cursor = delegate.cursor();
        return new ByteDouble2IntTableCursor() {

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
            public double column() {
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
