/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, an {@code byte} column and a {@code float} value.
 *
 * @param <R> the row type
 */
@FunctionalInterface
public interface ObjByteFloatConsumer<R> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, byte column, float value);

}
