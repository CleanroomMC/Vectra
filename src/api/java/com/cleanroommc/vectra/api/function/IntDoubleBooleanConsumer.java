/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code int} row, an {@code double} column and a {@code boolean} value.
 */
@FunctionalInterface
public interface IntDoubleBooleanConsumer {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(int row, double column, boolean value);

}
