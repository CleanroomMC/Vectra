/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntFunction;
import com.cleanroommc.vectra.api.function.IntIntObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2ObjHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

@SuppressWarnings("unchecked")
public final class ImmutableIntInt2ObjTable<V> implements IntInt2ObjTable<V>, Immutable {

    private static final IntInt2ObjTable<?> EMPTY = new ImmutableIntInt2ObjTable<>(new IntInt2ObjHashTable<>());

    private final IntInt2ObjTable<V> delegate;
    private final IntGrid grid;
    private final Object[] values;

    private ImmutableIntInt2ObjTable(IntInt2ObjTable<V> delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2ObjTable(IntInt2ObjTable<V> source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new Object[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static <V> IntInt2ObjTable<V> of() {
        return (IntInt2ObjTable<V>) EMPTY;
    }

    public static <V> IntInt2ObjTable<V> copyOf(IntInt2ObjTable<V> source) {
        if (source instanceof ImmutableIntInt2ObjTable<?> immutable) {
            return (IntInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static <V> IntInt2ObjTable<V> wrap(IntInt2ObjTable<V> target) {
        if (target instanceof ImmutableIntInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static <V> IntInt2ObjTable<V> freeze(IntInt2ObjTable<V> source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2ObjHashTable<?>) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2ObjTable<>(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2ObjTable<>(source);
        }
        IntInt2ObjHashTable<V> snapshot = new IntInt2ObjHashTable<>(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2ObjTable<>(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public V get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? null : (V) values[i];
    }

    @Override
    public V getOrDefault(int row, int column, V fallback) {
        if (grid == null) {
            return delegate.getOrDefault(row, column, fallback);
        }
        int i = grid.index(row, column);
        return grid.contains(i) ? (V) values[i] : fallback;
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
    public V put(int row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, int column, IntIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntObjConsumer<? super V> action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), (V) values[i]);
        }
    }

    @Override
    public IntInt2ObjTableCursor<V> cursor() {
        IntInt2ObjTableCursor<V> cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2ObjTableCursor<>() {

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
            public V value() {
                return grid == null ? cursor.value() : (V) values[index()];
            }

            @Override
            public void value(V value) {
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
