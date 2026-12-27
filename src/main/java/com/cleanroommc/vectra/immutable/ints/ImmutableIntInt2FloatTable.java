/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntIntToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2FloatHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2FloatTable implements IntInt2FloatTable, Immutable {

    private static final IntInt2FloatTable EMPTY = new ImmutableIntInt2FloatTable(new IntInt2FloatHashTable());

    private final IntInt2FloatTable delegate;
    private final IntGrid grid;
    private final float[] values;

    private ImmutableIntInt2FloatTable(IntInt2FloatTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2FloatTable(IntInt2FloatTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new float[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2FloatTable of() {
        return EMPTY;
    }

    public static IntInt2FloatTable copyOf(IntInt2FloatTable source) {
        if (source instanceof ImmutableIntInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2FloatTable wrap(IntInt2FloatTable target) {
        if (target instanceof ImmutableIntInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2FloatTable freeze(IntInt2FloatTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2FloatHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2FloatTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2FloatTable(source);
        }
        IntInt2FloatHashTable snapshot = new IntInt2FloatHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2FloatTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public float get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public float getOrDefault(int row, int column, float fallback) {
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
    public float put(int row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, int column, IntIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntFloatConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2FloatTableCursor cursor() {
        IntInt2FloatTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2FloatTableCursor() {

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
            public float value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(float value) {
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
