/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.collection.doubles;

/**
 * Unboxed iterator over {@code double} elements.
 */
public interface DoubleIterator {

    /**
     * Returns {@code true} if the iteration has more elements. In other words, returns {@code true} if
     * {@link #nextDouble()} would return an element rather than throw.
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
    double nextDouble();

    /**
     * Removes the element last returned by {@link #nextDouble()}.
     *
     * @throws UnsupportedOperationException if the collection is unmodifiable
     * @throws IllegalStateException if {@link #nextDouble()} has not been called, or the element was already removed
     */
    void remove();

}
