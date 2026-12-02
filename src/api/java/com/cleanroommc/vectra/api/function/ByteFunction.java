/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Function that accepts a {@code byte} argument and produces a result.
 *
 * @param <R> the type of the result
 */
@FunctionalInterface
public interface ByteFunction<R> {

    /**
     * Applies this function to the given argument.
     *
     * @param value the function argument
     * @return the function result
     */
    R apply(byte value);

}
