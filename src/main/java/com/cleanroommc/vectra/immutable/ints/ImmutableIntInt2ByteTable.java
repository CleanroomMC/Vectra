/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntByteConsumer;
import com.cleanroommc.vectra.api.function.IntIntToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2ByteHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2ByteTable implements IntInt2ByteTable, Immutable {

    private static final IntInt2ByteTable EMPTY = new ImmutableIntInt2ByteTable(new IntInt2ByteHashTable());

    private final IntInt2ByteTable delegate;
    private final IntGrid grid;
    private final byte[] values;

    private ImmutableIntInt2ByteTable(IntInt2ByteTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2ByteTable(IntInt2ByteTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new byte[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2ByteTable of() {
        return EMPTY;
    }

    public static IntInt2ByteTable copyOf(IntInt2ByteTable source) {
        if (source instanceof ImmutableIntInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2ByteTable wrap(IntInt2ByteTable target) {
        if (target instanceof ImmutableIntInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2ByteTable freeze(IntInt2ByteTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2ByteHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2ByteTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2ByteTable(source);
        }
        IntInt2ByteHashTable snapshot = new IntInt2ByteHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2ByteTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public byte get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public byte getOrDefault(int row, int column, byte fallback) {
        if (grid == null) {
            return delegate.getOrDefault(row, column, fallback);
        }
        int i = grid.index(row, column);
        return grid.contains(i) ? values[i] : fallback;
    }

    @Override
    public boolean contains(int row, int column) {
        if (grid == null) {
            return delegate.contains(row, column);
        }
        int i = grid.index(row, column);
        return grid.contains(i);
    }

    @Override
    public byte put(int row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, int column, IntIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntByteConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2ByteTableCursor cursor() {
        IntInt2ByteTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2ByteTableCursor() {

            private int current = -1;
            private int next = grid == null ? -1 : grid.next(0);

            @Override
            public boolean hasNext() {
                return grid == null ? cursor.hasNext() : next >= 0;
            }

            @Override
            public void next() {
                if (grid == null) {
                    cursor.next();
                    return;
                }
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                current = next;
                next = grid.next(current + 1);
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int row() {
                return grid == null ? cursor.row() : grid.row(index());
            }

            @Override
            public int column() {
                return grid == null ? cursor.column() : grid.column(index());
            }

            @Override
            public byte value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

            private int index() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return current;
            }

        };
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

}
