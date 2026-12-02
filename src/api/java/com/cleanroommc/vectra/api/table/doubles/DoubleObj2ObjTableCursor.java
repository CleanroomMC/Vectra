/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.doubles;

import com.cleanroommc.vectra.api.trait.Cursor;

/**
 * Cursor over the cells of a {@link DoubleObj2ObjTable}. Call {@link #next()} before reading the current cell.
 *
 * @param <C> the column type
 * @param <V> the value type
 */
public interface DoubleObj2ObjTableCursor<C, V> extends Cursor {

    /**
     * Returns the row of the current cell.
     *
     * @return the row
     * @throws IllegalStateException if there is no current cell
     */
    double row();

    /**
     * Returns the column of the current cell.
     *
     * @return the column
     * @throws IllegalStateException if there is no current cell
     */
    C column();

    /**
     * Returns the value of the current cell.
     *
     * @return the value
     * @throws IllegalStateException if there is no current cell
     */
    V value();

    /**
     * Replaces the value of the current cell.
     *
     * @param value the new value
     * @throws IllegalStateException if there is no current cell
     */
    void value(V value);

}
