/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.set.objs.ObjHashSet;

import java.util.function.Predicate;

/**
 * Search index over the string keys of a set or map that owns the keys. The owner reports keys it adds and how many it
 * removes. Removed keys stay in the index until the next bake and are skipped through the owner's liveness test, which
 * runs only once a key was removed since the last bake.
 *
 * <p>New keys land in a pending set that queries scan linearly. A query that finds it larger than a sixteenth of the
 * baked part first bakes every live key into the query structure, so bulk inserts bake once.
 */
public abstract sealed class KeyIndex permits PrefixIndex, SubstringIndex {

    private static final int MIN_PENDING = 256;

    final Predicate<String> live;
    private final ObjHashSet<String> owner;

    private ObjHashSet<String> pending;

    private int removed;

    KeyIndex(Predicate<String> live) {
        this.live = live;
        owner = null;
        pending = new ObjHashSet<>(0);
    }

    KeyIndex(ObjHashSet<String> owner) {
        live = owner::contains;
        this.owner = owner;
        pending = owner;
    }

    /**
     * Records a key that the owner just added.
     *
     * @param key the new key
     */
    public final void added(String key) {

        // Until the first bake, the owning set already holds exactly the pending keys.
        if (pending == owner) {
            return;
        }

        // The owner reports only keys it lacked, so a baked key comes back only after a removal.
        if (removed == 0 || !isBaked(key)) {
            pending.add(key);
        }
    }

    /**
     * Records that the owner just removed {@code count} keys.
     *
     * @param count the number of removed keys
     */
    public final void removed(int count) {
        if (pending != owner) {
            removed += count;
        }
    }

    /**
     * Forgets every key.
     */
    public final void clear() {
        pending = owner == null ? new ObjHashSet<>(0) : owner;
        removed = 0;
        rebuild(new String[0], 0);
    }

    /**
     * Calls {@code action} for each live key that matches {@code query}, until it returns {@code false}.
     *
     * @param query the prefix or substring
     * @param action receives matching keys and returns {@code false} to stop
     * @return {@code false} if {@code action} stopped the walk
     */
    public final boolean forEach(String query, Predicate<? super String> action) {
        if (pending.size() > Math.max(MIN_PENDING, bakedSize() >> 4)
                || (removed > MIN_PENDING && removed > bakedSize() >> 1)) {
            bake();
        }
        if (!forEachBaked(query, action)) {
            return false;
        }
        if (pending.isEmpty()) {
            return true;
        }
        return pending.forEachWhile(key -> !matches(key, query) || !alive(key) || action.test(key));
    }

    final boolean alive(String key) {
        return removed == 0 || live.test(key);
    }

    /**
     * Returns {@code true} if no key was removed since the last bake, so every baked key is live.
     */
    final boolean allAlive() {
        return removed == 0;
    }

    abstract int bakedSize();

    abstract boolean isBaked(String key);

    abstract boolean matches(String key, String query);

    /**
     * Replaces the baked part with the first {@code size} entries of {@code keys}, which hold no duplicates. The
     * array may be kept and reordered.
     */
    abstract void rebuild(String[] keys, int size);

    abstract boolean forEachBaked(String query, Predicate<? super String> action);

    private void bake() {
        String[] keys = new String[bakedSize() + pending.size()];
        int[] n = { 0 };
        forEachBaked("", key -> {
            keys[n[0]++] = key;
            return true;
        });
        pending.forEach(key -> {
            if (alive(key)) {
                keys[n[0]++] = key;
            }
        });
        pending = new ObjHashSet<>(0);
        removed = 0;
        rebuild(keys, n[0]);
    }

}
