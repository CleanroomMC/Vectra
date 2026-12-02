/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code short} row, an {@code double} column and a {@code float} value.
 */
@FunctionalInterface
public interface ShortDoubleFloatConsumer {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(short row, double column, float value);

}
