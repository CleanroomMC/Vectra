/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongCharConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2CharHashTable;

public final class ImmutableByteLong2CharTable implements ByteLong2CharTable, Immutable {

    private static final ByteLong2CharTable EMPTY = new ImmutableByteLong2CharTable(new ByteLong2CharHashTable());

    private final ByteLong2CharTable delegate;

    private ImmutableByteLong2CharTable(ByteLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2CharTable of() {
        return EMPTY;
    }

    public static ByteLong2CharTable copyOf(ByteLong2CharTable source) {
        if (source instanceof ImmutableByteLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2CharHashTable copy = new ByteLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2CharTable(copy);
    }

    public static ByteLong2CharTable wrap(ByteLong2CharTable target) {
        if (target instanceof ImmutableByteLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, long column, ByteLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2CharTableCursor cursor() {
        ByteLong2CharTableCursor cursor = delegate.cursor();
        return new ByteLong2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
