/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.collection.booleans;

/**
 * Unboxed iterator over {@code boolean} elements.
 */
public interface BooleanIterator {

    /**
     * Returns {@code true} if the iteration has more elements. In other words, returns {@code true} if
     * {@link #nextBoolean()} would return an element rather than throw.
     *
     * @return {@code true} if the iteration has more elements
     */
    boolean hasNext();

    /**
     * Returns the next element.
     *
     * @return the next element
     * @throws java.util.NoSuchElementException if there are no more elements
     */
    boolean nextBoolean();

    /**
     * Removes the element last returned by {@link #nextBoolean()}.
     *
     * @throws UnsupportedOperationException if the collection is unmodifiable
     * @throws IllegalStateException if {@link #nextBoolean()} has not been called, or the element was already removed
     */
    void remove();

}
