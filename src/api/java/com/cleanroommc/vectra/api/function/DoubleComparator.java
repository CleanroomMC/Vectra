/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Orders two {@code long} values without boxing them, as {@link java.util.Comparator} does for objects.
 */
@FunctionalInterface
public interface DoubleComparator {

    /**
     * Compares two values.
     *
     * @param a the first value
     * @param b the second value
     * @return a negative number, zero or a positive number as {@code a} is less than, equal to or greater than
     * {@code b}
     */
    int compare(double a, double b);

    /**
     * Returns a comparator that imposes the reverse of this ordering.
     *
     * @return the reversed comparator
     */
    default DoubleComparator reversed() {
        return (a, b) -> compare(b, a);
    }

}
