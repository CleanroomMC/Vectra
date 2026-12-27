/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatByteConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2ByteHashTable;

public final class ImmutableShortFloat2ByteTable implements ShortFloat2ByteTable, Immutable {

    private static final ShortFloat2ByteTable EMPTY = new ImmutableShortFloat2ByteTable(new ShortFloat2ByteHashTable());

    private final ShortFloat2ByteTable delegate;

    private ImmutableShortFloat2ByteTable(ShortFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2ByteTable of() {
        return EMPTY;
    }

    public static ShortFloat2ByteTable copyOf(ShortFloat2ByteTable source) {
        if (source instanceof ImmutableShortFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2ByteHashTable copy = new ShortFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2ByteTable(copy);
    }

    public static ShortFloat2ByteTable wrap(ShortFloat2ByteTable target) {
        if (target instanceof ImmutableShortFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, float column, ShortFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2ByteTableCursor cursor() {
        ShortFloat2ByteTableCursor cursor = delegate.cursor();
        return new ShortFloat2ByteTableCursor() {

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
            public float column() {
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
