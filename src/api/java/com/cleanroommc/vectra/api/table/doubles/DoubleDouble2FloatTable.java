/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.doubles;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.DoubleDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToFloatFunction;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleDouble2FloatTable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2FloatHashTable;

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
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 0, jdkEquivalent = Map.class, keyType = double.class,
        columnType = double.class, valueType = float.class)
public interface DoubleDouble2FloatTable extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @return an empty unmodifiable table
     */
    static DoubleDouble2FloatTable of() {
        return ImmutableDoubleDouble2FloatTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static DoubleDouble2FloatTable copyOf(DoubleDouble2FloatTable table) {
        return ImmutableDoubleDouble2FloatTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleDouble2FloatHashTable());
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
        return new Builder(new DoubleDouble2FloatHashTable(expectedSize));
    }

    /**
     * Returns a new, empty {@link DoubleDouble2FloatHashTable}.
     *
     * @return a new table
     */
    static DoubleDouble2FloatTable create() {
        return new DoubleDouble2FloatHashTable();
    }

    /**
     * Returns a new, empty {@link DoubleDouble2FloatHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static DoubleDouble2FloatTable create(int expectedSize) {
        return new DoubleDouble2FloatHashTable(expectedSize);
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
    float get(double row, double column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    float getOrDefault(double row, double column, float fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(double row, double column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    float put(double row, double column, float value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    float remove(double row, double column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    float addAndGet(double row, double column, float delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    float computeIfAbsent(double row, double column, DoubleDoubleToFloatFunction mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(DoubleDoubleFloatConsumer action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    DoubleDouble2FloatTableCursor cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     */
    final class Builder {

        private DoubleDouble2FloatHashTable target;

        private Builder(DoubleDouble2FloatHashTable target) {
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
        public Builder put(double row, double column, float value) {
            DoubleDouble2FloatHashTable target = target();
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
        public Builder putAll(DoubleDouble2FloatTable cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public DoubleDouble2FloatTable build() {
            DoubleDouble2FloatTable built = ImmutableDoubleDouble2FloatTable.wrap(target());
            target = null;
            return built;
        }

        private DoubleDouble2FloatHashTable target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
