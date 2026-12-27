/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A structure that reports how many elements, entries or cells it holds, so that code such as a metrics page can
 * handle unrelated Vectra types alike. What {@link #size()} counts, and how exact it is while other threads write,
 * depends on the implementation.
 */
public interface Sized {

    /**
     * Returns the number of elements, entries or cells.
     *
     * @return the current size
     */
    int size();

    /**
     * Returns {@code true} if this structure holds nothing.
     *
     * @return {@code true} if this structure holds nothing
     */
    default boolean isEmpty() {
        return size() == 0;
    }

}
