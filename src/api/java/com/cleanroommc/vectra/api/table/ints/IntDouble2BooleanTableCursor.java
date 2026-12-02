/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.ints;

import com.cleanroommc.vectra.api.trait.Cursor;

/**
 * Cursor over the cells of a {@link IntDouble2BooleanTable}. Call {@link #next()} before reading the current cell.
 */
public interface IntDouble2BooleanTableCursor extends Cursor {

    /**
     * Returns the row of the current cell.
     *
     * @return the row
     * @throws IllegalStateException if there is no current cell
     */
    int row();

    /**
     * Returns the column of the current cell.
     *
     * @return the column
     * @throws IllegalStateException if there is no current cell
     */
    double column();

    /**
     * Returns the value of the current cell.
     *
     * @return the value
     * @throws IllegalStateException if there is no current cell
     */
    boolean value();

    /**
     * Replaces the value of the current cell.
     *
     * @param value the new value
     * @throws IllegalStateException if there is no current cell
     */
    void value(boolean value);

}
