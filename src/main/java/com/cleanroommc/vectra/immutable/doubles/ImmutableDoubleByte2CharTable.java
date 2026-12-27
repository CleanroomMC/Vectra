/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2CharHashTable;

public final class ImmutableDoubleByte2CharTable implements DoubleByte2CharTable, Immutable {

    private static final DoubleByte2CharTable EMPTY = new ImmutableDoubleByte2CharTable(new DoubleByte2CharHashTable());

    private final DoubleByte2CharTable delegate;

    private ImmutableDoubleByte2CharTable(DoubleByte2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2CharTable of() {
        return EMPTY;
    }

    public static DoubleByte2CharTable copyOf(DoubleByte2CharTable source) {
        if (source instanceof ImmutableDoubleByte2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2CharHashTable copy = new DoubleByte2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2CharTable(copy);
    }

    public static DoubleByte2CharTable wrap(DoubleByte2CharTable target) {
        if (target instanceof ImmutableDoubleByte2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, byte column, DoubleByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2CharTableCursor cursor() {
        DoubleByte2CharTableCursor cursor = delegate.cursor();
        return new DoubleByte2CharTableCursor() {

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
