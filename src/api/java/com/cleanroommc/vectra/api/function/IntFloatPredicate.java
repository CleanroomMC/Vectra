/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Tests an {@code int} key and a {@code float} value.
 */
@FunctionalInterface
public interface IntFloatPredicate {

    /**
     * Evaluates this predicate on the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if the key and value match the predicate, otherwise {@code false}
     */
    boolean test(int key, float value);

}
