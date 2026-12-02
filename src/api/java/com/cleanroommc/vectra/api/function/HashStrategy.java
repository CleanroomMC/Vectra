/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Hashing and equality for keys of a custom hash map, in place of the keys' own {@code hashCode} and {@code equals}.
 *
 * <p>Use one for keys whose own methods are slow, wrong for the purpose (arrays), or not compiled into tight code (records
 * compare through method handles). {@link #equals(Object, Object)} must be an equivalence relation, and equal keys must
 * hash alike. The map never passes {@code null} to either method.
 *
 * @param <K> the key type
 */
public interface HashStrategy<K> {

    /**
     * Returns a hash code for {@code key}.
     *
     * <p>Keys that {@link #equals(Object, Object)} judges equal must return the same hash code. The map never passes
     * {@code null}.
     *
     * @param key the key
     * @return a hash code for {@code key}
     */
    int hashCode(K key);

    /**
     * Returns {@code true} if {@code a} and {@code b} are equal keys.
     *
     * <p>This must be an equivalence relation, as {@link Object#equals(Object)} describes, and agree with
     * {@link #hashCode(Object)}. The map never passes {@code null}.
     *
     * @param a the first key
     * @param b the second key
     * @return {@code true} if {@code a} and {@code b} are equal keys
     */
    boolean equals(K a, K b);

}
