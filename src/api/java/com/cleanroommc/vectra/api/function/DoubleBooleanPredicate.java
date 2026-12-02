/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Tests an {@code double} key and a {@code boolean} value.
 */
@FunctionalInterface
public interface DoubleBooleanPredicate {

    /**
     * Evaluates this predicate on the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if the key and value match the predicate, otherwise {@code false}
     */
    boolean test(double key, boolean value);

}
