/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharIntConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2IntHashTable;

public final class ImmutableByteChar2IntTable implements ByteChar2IntTable, Immutable {

    private static final ByteChar2IntTable EMPTY = new ImmutableByteChar2IntTable(new ByteChar2IntHashTable());

    private final ByteChar2IntTable delegate;

    private ImmutableByteChar2IntTable(ByteChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2IntTable of() {
        return EMPTY;
    }

    public static ByteChar2IntTable copyOf(ByteChar2IntTable source) {
        if (source instanceof ImmutableByteChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2IntHashTable copy = new ByteChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2IntTable(copy);
    }

    public static ByteChar2IntTable wrap(ByteChar2IntTable target) {
        if (target instanceof ImmutableByteChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, char column, ByteCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2IntTableCursor cursor() {
        ByteChar2IntTableCursor cursor = delegate.cursor();
        return new ByteChar2IntTableCursor() {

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
