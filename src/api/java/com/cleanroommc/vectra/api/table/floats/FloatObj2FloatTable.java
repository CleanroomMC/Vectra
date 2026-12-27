/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.floats;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.FloatObjFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToFloatFunction;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatObj2FloatTable;
import com.cleanroommc.vectra.table.floats.FloatObj2FloatHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code 0}.
 *
 * <p>Columns are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <C> the column type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 1, jdkEquivalent = Map.class, keyType = float.class,
        columnType = Object.class, valueType = float.class)
public interface FloatObj2FloatTable<C> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <C> the column type
     * @return an empty unmodifiable table
     */
    static <C> FloatObj2FloatTable<C> of() {
        return ImmutableFloatObj2FloatTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param <C> the column type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <C> FloatObj2FloatTable<C> copyOf(FloatObj2FloatTable<C> table) {
        return ImmutableFloatObj2FloatTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <C> the column type
     * @return a new builder
     */
    static <C> Builder<C> builder() {
        return new Builder<>(new FloatObj2FloatHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <C> the column type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <C> Builder<C> builder(int expectedSize) {
        return new Builder<>(new FloatObj2FloatHashTable<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link FloatObj2FloatHashTable}.
     *
     * @param <C> the column type
     * @return a new table
     */
    static <C> FloatObj2FloatTable<C> create() {
        return new FloatObj2FloatHashTable<>();
    }

    /**
     * Returns a new, empty {@link FloatObj2FloatHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <C> the column type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <C> FloatObj2FloatTable<C> create(int expectedSize) {
        return new FloatObj2FloatHashTable<>(expectedSize);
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
    float get(float row, C column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    float getOrDefault(float row, C column, float fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(float row, C column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    float put(float row, C column, float value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    float remove(float row, C column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    float addAndGet(float row, C column, float delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    float computeIfAbsent(float row, C column, FloatObjToFloatFunction<? super C> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(FloatObjFloatConsumer<? super C> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    FloatObj2FloatTableCursor<C> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <C> the column type
     */
    final class Builder<C> {

        private FloatObj2FloatHashTable<C> target;

        private Builder(FloatObj2FloatHashTable<C> target) {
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
        public Builder<C> put(float row, C column, float value) {
            FloatObj2FloatHashTable<C> target = target();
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
        public Builder<C> putAll(FloatObj2FloatTable<C> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public FloatObj2FloatTable<C> build() {
            FloatObj2FloatTable<C> built = ImmutableFloatObj2FloatTable.wrap(target());
            target = null;
            return built;
        }

        private FloatObj2FloatHashTable<C> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
