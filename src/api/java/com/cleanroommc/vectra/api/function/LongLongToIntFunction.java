/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps two {@code long} arguments to an {@code int}.
 */
@FunctionalInterface
public interface LongLongToIntFunction {

    /**
     * Applies this function to the given arguments.
     *
     * @param a the first argument
     * @param b the second argument
     * @return the function result
     */
    int applyAsInt(long a, long b);

}
