/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code float} row, a column object and a {@code double} value.
 *
 * @param <C> the column type
 */
@FunctionalInterface
public interface FloatObjDoubleConsumer<C> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(float row, C column, double value);

}
