/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2IntHashTable;

public final class ImmutableDoubleByte2IntTable implements DoubleByte2IntTable, Immutable {

    private static final DoubleByte2IntTable EMPTY = new ImmutableDoubleByte2IntTable(new DoubleByte2IntHashTable());

    private final DoubleByte2IntTable delegate;

    private ImmutableDoubleByte2IntTable(DoubleByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2IntTable of() {
        return EMPTY;
    }

    public static DoubleByte2IntTable copyOf(DoubleByte2IntTable source) {
        if (source instanceof ImmutableDoubleByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2IntHashTable copy = new DoubleByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2IntTable(copy);
    }

    public static DoubleByte2IntTable wrap(DoubleByte2IntTable target) {
        if (target instanceof ImmutableDoubleByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, byte column, DoubleByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2IntTableCursor cursor() {
        DoubleByte2IntTableCursor cursor = delegate.cursor();
        return new DoubleByte2IntTableCursor() {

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
            public double row() {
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
