/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortByteConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2ByteHashTable;

public final class ImmutableFloatShort2ByteTable implements FloatShort2ByteTable, Immutable {

    private static final FloatShort2ByteTable EMPTY = new ImmutableFloatShort2ByteTable(new FloatShort2ByteHashTable());

    private final FloatShort2ByteTable delegate;

    private ImmutableFloatShort2ByteTable(FloatShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2ByteTable of() {
        return EMPTY;
    }

    public static FloatShort2ByteTable copyOf(FloatShort2ByteTable source) {
        if (source instanceof ImmutableFloatShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2ByteHashTable copy = new FloatShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2ByteTable(copy);
    }

    public static FloatShort2ByteTable wrap(FloatShort2ByteTable target) {
        if (target instanceof ImmutableFloatShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, short column, FloatShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2ByteTableCursor cursor() {
        FloatShort2ByteTableCursor cursor = delegate.cursor();
        return new FloatShort2ByteTableCursor() {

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
            public float row() {
                return cursor.row();
            }

            @Override
            public short column() {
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
