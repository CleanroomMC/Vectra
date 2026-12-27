/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2BooleanHashTable;

public final class ImmutableByteDouble2BooleanTable implements ByteDouble2BooleanTable, Immutable {

    private static final ByteDouble2BooleanTable EMPTY = new ImmutableByteDouble2BooleanTable(new ByteDouble2BooleanHashTable());

    private final ByteDouble2BooleanTable delegate;

    private ImmutableByteDouble2BooleanTable(ByteDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2BooleanTable of() {
        return EMPTY;
    }

    public static ByteDouble2BooleanTable copyOf(ByteDouble2BooleanTable source) {
        if (source instanceof ImmutableByteDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2BooleanHashTable copy = new ByteDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2BooleanTable(copy);
    }

    public static ByteDouble2BooleanTable wrap(ByteDouble2BooleanTable target) {
        if (target instanceof ImmutableByteDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, double column, ByteDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2BooleanTableCursor cursor() {
        ByteDouble2BooleanTableCursor cursor = delegate.cursor();
        return new ByteDouble2BooleanTableCursor() {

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
