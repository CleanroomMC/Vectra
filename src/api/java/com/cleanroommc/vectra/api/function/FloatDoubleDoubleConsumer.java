/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code float} row, an {@code double} column and a {@code double} value.
 */
@FunctionalInterface
public interface FloatDoubleDoubleConsumer {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(float row, double column, double value);

}
