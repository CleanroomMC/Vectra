/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.trait.Cursor;

/**
 * Allocation-free iteration over the entries of an {@link Obj2ObjMap}.
 *
 * <p>Call {@link #next()} before reading the first entry.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Obj2ObjCursor<K, V> extends Cursor {

    /**
     * Returns the key of the current entry.
     *
     * @return the key of the current entry
     * @throws IllegalStateException if {@link #next()} has not been called, or the current entry was removed through
     * this cursor
     */
    K key();

    /**
     * Returns the value of the current entry.
     *
     * <p>A concurrent map's cursor returns the value from its snapshot, or the last value set through this cursor.
     *
     * @return the value of the current entry
     * @throws IllegalStateException if {@link #next()} has not been called, or the current entry was removed through
     * this cursor
     */
    V value();

    /**
     * Replaces the value of the current entry, writing through to the map.
     *
     * <p>On a concurrent map this calls {@code put}, so it inserts the entry again if another thread removed it.
     *
     * @param value the new value
     * @throws UnsupportedOperationException if the map is unmodifiable
     * @throws IllegalStateException if {@link #next()} has not been called, or the current entry was removed through
     * this cursor
     * @throws NullPointerException if {@code value} is {@code null}
     */
    void value(V value);

}
