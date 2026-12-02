/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps an {@code double} row and a column object to a {@code short}.
 *
 * @param <C> the column type
 */
@FunctionalInterface
public interface DoubleObjToShortFunction<C> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    short applyAsShort(double row, C column);

}
