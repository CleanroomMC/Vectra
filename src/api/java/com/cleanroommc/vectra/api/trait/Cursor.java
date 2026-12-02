/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * Allocation-free iteration over the entries of a map. Subtypes add typed accessors for the current entry.
 *
 * <p>Call {@link #next()} before reading the first entry.
 */
public interface Cursor {

    /**
     * Returns {@code true} if there are more entries. In other words, returns {@code true} if {@link #next()} would
     * move to an entry rather than throw.
     *
     * @return {@code true} if there are more entries
     */
    boolean hasNext();

    /**
     * Moves to the next entry.
     *
     * @throws java.util.NoSuchElementException if there are no more entries
     */
    void next();

    /**
     * Removes the current entry.
     *
     * @throws UnsupportedOperationException if the map is unmodifiable
     * @throws IllegalStateException if there is no current entry, or it was already removed
     */
    void remove();

}
