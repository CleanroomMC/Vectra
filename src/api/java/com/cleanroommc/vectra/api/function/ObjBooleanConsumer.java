/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Operation that accepts an object and a {@code boolean} argument and returns no result.
 *
 * @param <T> the type of the object argument
 */
@FunctionalInterface
public interface ObjBooleanConsumer<T> {

    /**
     * Performs this operation on the given arguments.
     *
     * @param t the first input argument
     * @param value the second input argument
     */
    void accept(T t, boolean value);

}
