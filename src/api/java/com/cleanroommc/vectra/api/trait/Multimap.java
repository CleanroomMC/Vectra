/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A multimap groups values by key. Its size counts key-value pairs.
 */
public interface Multimap extends Sized {

    /**
     * @return {@code true} for sets of distinct values per key, {@code false} for lists that allow duplicates
     */
    default boolean hasDistinctValues() {
        return false;
    }

}
