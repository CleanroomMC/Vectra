/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToDoubleFunction;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjInt2DoubleTable;
import com.cleanroommc.vectra.table.objs.ObjInt2DoubleHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code 0}.
 *
 * <p>Rows are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <R> the row type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 1, jdkEquivalent = Map.class,
        keyType = Object.class, columnType = int.class, valueType = double.class)
public interface ObjInt2DoubleTable<R> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <R> the row type
     * @return an empty unmodifiable table
     */
    static <R> ObjInt2DoubleTable<R> of() {
        return ImmutableObjInt2DoubleTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param <R> the row type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <R> ObjInt2DoubleTable<R> copyOf(ObjInt2DoubleTable<R> table) {
        return ImmutableObjInt2DoubleTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <R> the row type
     * @return a new builder
     */
    static <R> Builder<R> builder() {
        return new Builder<>(new ObjInt2DoubleHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <R> the row type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R> Builder<R> builder(int expectedSize) {
        return new Builder<>(new ObjInt2DoubleHashTable<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjInt2DoubleHashTable}.
     *
     * @param <R> the row type
     * @return a new table
     */
    static <R> ObjInt2DoubleTable<R> create() {
        return new ObjInt2DoubleHashTable<>();
    }

    /**
     * Returns a new, empty {@link ObjInt2DoubleHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <R> the row type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R> ObjInt2DoubleTable<R> create(int expectedSize) {
        return new ObjInt2DoubleHashTable<>(expectedSize);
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
    double get(R row, int column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    double getOrDefault(R row, int column, double fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(R row, int column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    double put(R row, int column, double value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    double remove(R row, int column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    double addAndGet(R row, int column, double delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    double computeIfAbsent(R row, int column, ObjIntToDoubleFunction<? super R> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(ObjIntDoubleConsumer<? super R> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    ObjInt2DoubleTableCursor<R> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <R> the row type
     */
    final class Builder<R> {

        private ObjInt2DoubleHashTable<R> target;

        private Builder(ObjInt2DoubleHashTable<R> target) {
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
        public Builder<R> put(R row, int column, double value) {
            ObjInt2DoubleHashTable<R> target = target();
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
        public Builder<R> putAll(ObjInt2DoubleTable<R> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public ObjInt2DoubleTable<R> build() {
            ObjInt2DoubleTable<R> built = ImmutableObjInt2DoubleTable.wrap(target());
            target = null;
            return built;
        }

        private ObjInt2DoubleHashTable<R> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
