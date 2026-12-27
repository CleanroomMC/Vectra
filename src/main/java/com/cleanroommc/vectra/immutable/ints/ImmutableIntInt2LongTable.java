/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntLongConsumer;
import com.cleanroommc.vectra.api.function.IntIntToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2LongHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2LongTable implements IntInt2LongTable, Immutable {

    private static final IntInt2LongTable EMPTY = new ImmutableIntInt2LongTable(new IntInt2LongHashTable());

    private final IntInt2LongTable delegate;
    private final IntGrid grid;
    private final long[] values;

    private ImmutableIntInt2LongTable(IntInt2LongTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2LongTable(IntInt2LongTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new long[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2LongTable of() {
        return EMPTY;
    }

    public static IntInt2LongTable copyOf(IntInt2LongTable source) {
        if (source instanceof ImmutableIntInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2LongTable wrap(IntInt2LongTable target) {
        if (target instanceof ImmutableIntInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2LongTable freeze(IntInt2LongTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2LongHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2LongTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2LongTable(source);
        }
        IntInt2LongHashTable snapshot = new IntInt2LongHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2LongTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public long get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public long getOrDefault(int row, int column, long fallback) {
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
    public long put(int row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, int column, IntIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntLongConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2LongTableCursor cursor() {
        IntInt2LongTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2LongTableCursor() {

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
            public long value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(long value) {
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
