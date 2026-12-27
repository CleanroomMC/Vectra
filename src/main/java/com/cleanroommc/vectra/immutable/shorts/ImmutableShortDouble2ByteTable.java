/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2ByteHashTable;

public final class ImmutableShortDouble2ByteTable implements ShortDouble2ByteTable, Immutable {

    private static final ShortDouble2ByteTable EMPTY = new ImmutableShortDouble2ByteTable(new ShortDouble2ByteHashTable());

    private final ShortDouble2ByteTable delegate;

    private ImmutableShortDouble2ByteTable(ShortDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2ByteTable of() {
        return EMPTY;
    }

    public static ShortDouble2ByteTable copyOf(ShortDouble2ByteTable source) {
        if (source instanceof ImmutableShortDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2ByteHashTable copy = new ShortDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2ByteTable(copy);
    }

    public static ShortDouble2ByteTable wrap(ShortDouble2ByteTable target) {
        if (target instanceof ImmutableShortDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, double column, ShortDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2ByteTableCursor cursor() {
        ShortDouble2ByteTableCursor cursor = delegate.cursor();
        return new ShortDouble2ByteTableCursor() {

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
            public double column() {
                return cursor.column();
            }

            @Override
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
