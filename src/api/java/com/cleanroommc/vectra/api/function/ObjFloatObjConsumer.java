/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, an {@code float} column and a value object.
 *
 * @param <R> the row type
 * @param <V> the value type
 */
@FunctionalInterface
public interface ObjFloatObjConsumer<R, V> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, float column, V value);

}
