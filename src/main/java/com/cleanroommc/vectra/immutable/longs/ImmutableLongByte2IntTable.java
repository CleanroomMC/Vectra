/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteIntConsumer;
import com.cleanroommc.vectra.api.function.LongByteToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2IntHashTable;

public final class ImmutableLongByte2IntTable implements LongByte2IntTable, Immutable {

    private static final LongByte2IntTable EMPTY = new ImmutableLongByte2IntTable(new LongByte2IntHashTable());

    private final LongByte2IntTable delegate;

    private ImmutableLongByte2IntTable(LongByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2IntTable of() {
        return EMPTY;
    }

    public static LongByte2IntTable copyOf(LongByte2IntTable source) {
        if (source instanceof ImmutableLongByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2IntHashTable copy = new LongByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2IntTable(copy);
    }

    public static LongByte2IntTable wrap(LongByte2IntTable target) {
        if (target instanceof ImmutableLongByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, byte column, LongByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2IntTableCursor cursor() {
        LongByte2IntTableCursor cursor = delegate.cursor();
        return new LongByte2IntTableCursor() {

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
            public long row() {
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
