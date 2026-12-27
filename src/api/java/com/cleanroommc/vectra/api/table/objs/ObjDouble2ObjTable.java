/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjDoubleFunction;
import com.cleanroommc.vectra.api.function.ObjDoubleObjConsumer;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjDouble2ObjTable;
import com.cleanroommc.vectra.table.objs.ObjDouble2ObjHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code null}.
 *
 * <p>Values must not be {@code null}.
 *
 * <p>Rows are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <R> the row type
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 2, jdkEquivalent = Map.class,
        keyType = Object.class, columnType = double.class, valueType = Object.class)
public interface ObjDouble2ObjTable<R, V> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @return an empty unmodifiable table
     */
    static <R, V> ObjDouble2ObjTable<R, V> of() {
        return ImmutableObjDouble2ObjTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <R, V> ObjDouble2ObjTable<R, V> copyOf(ObjDouble2ObjTable<R, V> table) {
        return ImmutableObjDouble2ObjTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @return a new builder
     */
    static <R, V> Builder<R, V> builder() {
        return new Builder<>(new ObjDouble2ObjHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, V> Builder<R, V> builder(int expectedSize) {
        return new Builder<>(new ObjDouble2ObjHashTable<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjDouble2ObjHashTable}.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @return a new table
     */
    static <R, V> ObjDouble2ObjTable<R, V> create() {
        return new ObjDouble2ObjHashTable<>();
    }

    /**
     * Returns a new, empty {@link ObjDouble2ObjHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <R> the row type
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, V> ObjDouble2ObjTable<R, V> create(int expectedSize) {
        return new ObjDouble2ObjHashTable<>(expectedSize);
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
    V get(R row, double column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    V getOrDefault(R row, double column, V fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(R row, double column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code null} if the cell was missing
     */
    V put(R row, double column, V value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code null} if the cell was missing
     */
    V remove(R row, double column);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing. A {@code null}
     * result stores nothing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    V computeIfAbsent(R row, double column, ObjDoubleFunction<? super R, ? extends V> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(ObjDoubleObjConsumer<? super R, ? super V> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    ObjDouble2ObjTableCursor<R, V> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <R> the row type
     * @param <V> the value type
     */
    final class Builder<R, V> {

        private ObjDouble2ObjHashTable<R, V> target;

        private Builder(ObjDouble2ObjHashTable<R, V> target) {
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
        public Builder<R, V> put(R row, double column, V value) {
            ObjDouble2ObjHashTable<R, V> target = target();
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
        public Builder<R, V> putAll(ObjDouble2ObjTable<R, V> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public ObjDouble2ObjTable<R, V> build() {
            ObjDouble2ObjTable<R, V> built = ImmutableObjDouble2ObjTable.wrap(target());
            target = null;
            return built;
        }

        private ObjDouble2ObjHashTable<R, V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
