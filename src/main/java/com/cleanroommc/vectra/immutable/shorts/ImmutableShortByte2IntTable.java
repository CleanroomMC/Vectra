/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteIntConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2IntHashTable;

public final class ImmutableShortByte2IntTable implements ShortByte2IntTable, Immutable {

    private static final ShortByte2IntTable EMPTY = new ImmutableShortByte2IntTable(new ShortByte2IntHashTable());

    private final ShortByte2IntTable delegate;

    private ImmutableShortByte2IntTable(ShortByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2IntTable of() {
        return EMPTY;
    }

    public static ShortByte2IntTable copyOf(ShortByte2IntTable source) {
        if (source instanceof ImmutableShortByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2IntHashTable copy = new ShortByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2IntTable(copy);
    }

    public static ShortByte2IntTable wrap(ShortByte2IntTable target) {
        if (target instanceof ImmutableShortByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, byte column, ShortByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2IntTableCursor cursor() {
        ShortByte2IntTableCursor cursor = delegate.cursor();
        return new ShortByte2IntTableCursor() {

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
            public short row() {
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
