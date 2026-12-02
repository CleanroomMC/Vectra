/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code byte} row, a column object and a value object.
 *
 * @param <C> the column type
 * @param <V> the value type
 */
@FunctionalInterface
public interface ByteObjObjConsumer<C, V> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(byte row, C column, V value);

}
