/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Function that produces a {@code byte} result.
 *
 * @param <T> the type of the input
 */
@FunctionalInterface
public interface ToByteFunction<T> {

    /**
     * Applies this function to the given argument.
     *
     * @param value the function argument
     * @return the function result
     */
    byte applyAsByte(T value);

}
