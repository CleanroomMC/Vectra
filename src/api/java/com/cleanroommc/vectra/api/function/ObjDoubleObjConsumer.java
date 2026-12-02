/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, an {@code double} column and a value object.
 *
 * @param <R> the row type
 * @param <V> the value type
 */
@FunctionalInterface
public interface ObjDoubleObjConsumer<R, V> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, double column, V value);

}
