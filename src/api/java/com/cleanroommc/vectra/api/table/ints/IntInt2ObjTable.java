/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.ints;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.IntIntFunction;
import com.cleanroommc.vectra.api.function.IntIntObjConsumer;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentIntInt2ObjHashTable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntInt2ObjTable;
import com.cleanroommc.vectra.table.ints.IntInt2ObjHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code null}.
 *
 * <p>Values must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 1, jdkEquivalent = Map.class, keyType = int.class,
        columnType = int.class, valueType = Object.class)
public interface IntInt2ObjTable<V> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <V> the value type
     * @return an empty unmodifiable table
     */
    static <V> IntInt2ObjTable<V> of() {
        return ImmutableIntInt2ObjTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. An existing {@code ImmutableIntInt2ObjTable} is reused.
     *
     * <p>Use this for a grid that stops changing. Dense hash tables can store cells in a flat array and
     * index them directly by coordinate. Sparse grids retain hash storage.
     *
     * @param <V> the value type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <V> IntInt2ObjTable<V> copyOf(IntInt2ObjTable<V> table) {
        return ImmutableIntInt2ObjTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new IntInt2ObjHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedSize) {
        return new Builder<>(new IntInt2ObjHashTable<>(expectedSize));
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @param <V> the value type
     * @return a new concurrent table
     */
    static <V> IntInt2ObjTable<V> concurrent() {
        return new ConcurrentIntInt2ObjHashTable<>();
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new concurrent table
     */
    static <V> IntInt2ObjTable<V> concurrent(int expectedSize) {
        return new ConcurrentIntInt2ObjHashTable<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntInt2ObjHashTable}.
     *
     * @param <V> the value type
     * @return a new table
     */
    static <V> IntInt2ObjTable<V> create() {
        return new IntInt2ObjHashTable<>();
    }

    /**
     * Returns a new, empty {@link IntInt2ObjHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> IntInt2ObjTable<V> create(int expectedSize) {
        return new IntInt2ObjHashTable<>(expectedSize);
    }

    /**
     * Returns the number of cells.
     *
     * @return the number of cells
     */
    int size();

    /**
     * Returns {@code true} if this table holds no cells.
     *
     * @return {@code true} if empty
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns the value of a cell, or {@code null} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @return the value, or {@code null}
     */
    V get(int row, int column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    V getOrDefault(int row, int column, V fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(int row, int column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code null} if the cell was missing
     */
    V put(int row, int column, V value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code null} if the cell was missing
     */
    V remove(int row, int column);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing. A {@code null}
     * result stores nothing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    V computeIfAbsent(int row, int column, IntIntFunction<? extends V> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(IntIntObjConsumer<? super V> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    IntInt2ObjTableCursor<V> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private IntInt2ObjHashTable<V> target;

        private Builder(IntInt2ObjHashTable<V> target) {
            this.target = target;
        }

        /**
         * Puts one cell.
         *
         * @param row the row
         * @param column the column
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if the cell was already put
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<V> put(int row, int column, V value) {
            IntInt2ObjHashTable<V> target = target();
            if (target.contains(row, column)) {
                throw new IllegalArgumentException("Duplicate cell: (" + row + ", " + column + ")");
            }
            target.put(row, column, value);
            return this;
        }

        /**
         * Puts every cell of {@code cells}.
         *
         * @param cells the cells
         * @return this builder
         * @throws IllegalArgumentException if a cell was already put
         * @throws IllegalStateException if this builder already built
         */
        public Builder<V> putAll(IntInt2ObjTable<V> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public IntInt2ObjTable<V> build() {
            IntInt2ObjTable<V> built = ImmutableIntInt2ObjTable.wrap(target());
            target = null;
            return built;
        }

        private IntInt2ObjHashTable<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
