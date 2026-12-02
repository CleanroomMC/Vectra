/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps two {@code long} arguments to a result.
 *
 * @param <R> the result type
 */
@FunctionalInterface
public interface LongLongFunction<R> {

    /**
     * Applies this function to the given arguments.
     *
     * @param a the first argument
     * @param b the second argument
     * @return the function result
     */
    R apply(long a, long b);

}
