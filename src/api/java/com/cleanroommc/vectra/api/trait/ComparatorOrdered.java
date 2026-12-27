/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A structure ordered by a comparator or by natural order, such as a sorted map, a sorted set or a priority queue.
 *
 * @param <C> the comparator type, such as {@code IntComparator} or {@code Comparator<? super K>}
 */
public interface ComparatorOrdered<C> {

    /**
     * Returns the comparator that orders this structure, or {@code null} if it uses natural order.
     *
     * @return the comparator, or {@code null}
     */
    C comparator();

}
