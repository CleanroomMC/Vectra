/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.ints;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.IntIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntIntToBooleanFunction;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentIntInt2BooleanHashTable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntInt2BooleanTable;
import com.cleanroommc.vectra.table.ints.IntInt2BooleanHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code false}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 0, jdkEquivalent = Map.class,
        keyType = int.class, columnType = int.class, valueType = boolean.class)
public interface IntInt2BooleanTable extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @return an empty unmodifiable table
     */
    static IntInt2BooleanTable of() {
        return ImmutableIntInt2BooleanTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. An existing {@code ImmutableIntInt2BooleanTable} is reused.
     *
     * <p>Use this for a grid that stops changing. Dense hash tables can store cells in a flat array and
     * index them directly by coordinate. Sparse grids retain hash storage.
     *
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static IntInt2BooleanTable copyOf(IntInt2BooleanTable table) {
        return ImmutableIntInt2BooleanTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new IntInt2BooleanHashTable());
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
        return new Builder(new IntInt2BooleanHashTable(expectedSize));
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @return a new concurrent table
     */
    static IntInt2BooleanTable concurrent() {
        return new ConcurrentIntInt2BooleanHashTable();
    }

    /**
     * Returns a concurrent table with atomic single-cell operations.
     *
     * @param expectedSize the number of cells to expect
     * @return a new concurrent table
     */
    static IntInt2BooleanTable concurrent(int expectedSize) {
        return new ConcurrentIntInt2BooleanHashTable(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntInt2BooleanHashTable}.
     *
     * @return a new table
     */
    static IntInt2BooleanTable create() {
        return new IntInt2BooleanHashTable();
    }

    /**
     * Returns a new, empty {@link IntInt2BooleanHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static IntInt2BooleanTable create(int expectedSize) {
        return new IntInt2BooleanHashTable(expectedSize);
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
    boolean get(int row, int column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    boolean getOrDefault(int row, int column, boolean fallback);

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
    boolean put(int row, int column, boolean value);

    /**
     * Inverts the value at {@code (row, column)} and returns the new value. An absent cell counts as {@code false}
     * and is inserted as {@code true}.
     *
     * @param row the row key
     * @param column the column key
     * @return the new value
     * @throws UnsupportedOperationException if this table is unmodifiable
     */
    default boolean flip(int row, int column) {
        boolean value = !get(row, column);
        put(row, column, value);
        return value;
    }

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    boolean remove(int row, int column);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    boolean computeIfAbsent(int row, int column, IntIntToBooleanFunction mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(IntIntBooleanConsumer action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    IntInt2BooleanTableCursor cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     */
    final class Builder {

        private IntInt2BooleanHashTable target;

        private Builder(IntInt2BooleanHashTable target) {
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
        public Builder put(int row, int column, boolean value) {
            IntInt2BooleanHashTable target = target();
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
        public Builder putAll(IntInt2BooleanTable cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public IntInt2BooleanTable build() {
            IntInt2BooleanTable built = ImmutableIntInt2BooleanTable.wrap(target());
            target = null;
            return built;
        }

        private IntInt2BooleanHashTable target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
