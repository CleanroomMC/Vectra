/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.ints;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.IntIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntIntToDoubleFunction;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentIntInt2DoubleHashTable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntInt2DoubleTable;
import com.cleanroommc.vectra.table.ints.IntInt2DoubleHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code 0}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 0, jdkEquivalent = Map.class, keyType = int.class,
        columnType = int.class, valueType = double.class)
public interface IntInt2DoubleTable extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @return an empty unmodifiable table
     */
    static IntInt2DoubleTable of() {
        return ImmutableIntInt2DoubleTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. An existing {@code ImmutableIntInt2DoubleTable} is reused.
     *
     * <p>Use this for a grid that stops changing. Dense hash tables can store cells in a flat array and
     * index them directly by coordinate. Sparse grids retain hash storage.
     *
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static IntInt2DoubleTable copyOf(IntInt2DoubleTable table) {
        return ImmutableIntInt2DoubleTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new IntInt2DoubleHashTable());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new IntInt2DoubleHashTable(expectedSize));
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @return a new concurrent table
     */
    static IntInt2DoubleTable concurrent() {
        return new ConcurrentIntInt2DoubleHashTable();
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @param expectedSize the number of cells to expect
     * @return a new concurrent table
     */
    static IntInt2DoubleTable concurrent(int expectedSize) {
        return new ConcurrentIntInt2DoubleHashTable(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntInt2DoubleHashTable}.
     *
     * @return a new table
     */
    static IntInt2DoubleTable create() {
        return new IntInt2DoubleHashTable();
    }

    /**
     * Returns a new, empty {@link IntInt2DoubleHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static IntInt2DoubleTable create(int expectedSize) {
        return new IntInt2DoubleHashTable(expectedSize);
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
     * Returns the value of a cell, or {@code 0} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @return the value, or {@code 0}
     */
    double get(int row, int column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    double getOrDefault(int row, int column, double fallback);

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
     * @return the previous value, or {@code 0} if the cell was missing
     */
    double put(int row, int column, double value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    double remove(int row, int column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    double addAndGet(int row, int column, double delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    double computeIfAbsent(int row, int column, IntIntToDoubleFunction mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(IntIntDoubleConsumer action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    IntInt2DoubleTableCursor cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     */
    final class Builder {

        private IntInt2DoubleHashTable target;

        private Builder(IntInt2DoubleHashTable target) {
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
         */
        public Builder put(int row, int column, double value) {
            IntInt2DoubleHashTable target = target();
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
        public Builder putAll(IntInt2DoubleTable cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public IntInt2DoubleTable build() {
            IntInt2DoubleTable built = ImmutableIntInt2DoubleTable.wrap(target());
            target = null;
            return built;
        }

        private IntInt2DoubleHashTable target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
