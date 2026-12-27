/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2DoubleHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2DoubleTable implements IntInt2DoubleTable, Immutable {

    private static final IntInt2DoubleTable EMPTY = new ImmutableIntInt2DoubleTable(new IntInt2DoubleHashTable());

    private final IntInt2DoubleTable delegate;
    private final IntGrid grid;
    private final double[] values;

    private ImmutableIntInt2DoubleTable(IntInt2DoubleTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2DoubleTable(IntInt2DoubleTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new double[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2DoubleTable of() {
        return EMPTY;
    }

    public static IntInt2DoubleTable copyOf(IntInt2DoubleTable source) {
        if (source instanceof ImmutableIntInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2DoubleTable wrap(IntInt2DoubleTable target) {
        if (target instanceof ImmutableIntInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2DoubleTable freeze(IntInt2DoubleTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2DoubleHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2DoubleTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2DoubleTable(source);
        }
        IntInt2DoubleHashTable snapshot = new IntInt2DoubleHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2DoubleTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public double get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public double getOrDefault(int row, int column, double fallback) {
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
    public double put(int row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, int column, IntIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntDoubleConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2DoubleTableCursor cursor() {
        IntInt2DoubleTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2DoubleTableCursor() {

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
            public double value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(double value) {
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
