/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2BooleanHashTable;

public final class ImmutableByteChar2BooleanTable implements ByteChar2BooleanTable, Immutable {

    private static final ByteChar2BooleanTable EMPTY = new ImmutableByteChar2BooleanTable(new ByteChar2BooleanHashTable());

    private final ByteChar2BooleanTable delegate;

    private ImmutableByteChar2BooleanTable(ByteChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2BooleanTable of() {
        return EMPTY;
    }

    public static ByteChar2BooleanTable copyOf(ByteChar2BooleanTable source) {
        if (source instanceof ImmutableByteChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2BooleanHashTable copy = new ByteChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2BooleanTable(copy);
    }

    public static ByteChar2BooleanTable wrap(ByteChar2BooleanTable target) {
        if (target instanceof ImmutableByteChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, char column, ByteCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2BooleanTableCursor cursor() {
        ByteChar2BooleanTableCursor cursor = delegate.cursor();
        return new ByteChar2BooleanTableCursor() {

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
            public char column() {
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
