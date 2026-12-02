/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.memoize;

import java.util.function.Supplier;

/**
 * Caches the value of a source supplier. The first call computes it, and later calls return it until it expires or
 * {@link #reset()} is called. A value with no lifetime never expires.
 *
 * <p>Thread-safe. Concurrent first calls compute the value once. A failed computation caches nothing, so the next call
 * tries again.
 *
 * @param <T> the value type
 */
public final class MemoizedSupplier<T> implements Supplier<T> {

    private final Supplier<? extends T> source;
    private final long lifetime;

    private volatile boolean computed;
    private long computedAt;
    private T value;

    MemoizedSupplier(Supplier<? extends T> source, long lifetime) {
        this.source = source;
        this.lifetime = lifetime;
    }

    @Override
    public T get() {
        if (!fresh()) {
            synchronized (this) {
                if (!fresh()) {
                    value = source.get();
                    computedAt = System.nanoTime();
                    computed = true;
                }
            }
        }
        return value;
    }

    /**
     * Returns {@code true} if a value is cached and has not expired.
     *
     * @return {@code true} if the next call returns without computing
     */
    public boolean isComputed() {
        return fresh();
    }

    /**
     * Forgets the cached value, so the next call computes it again.
     */
    public void reset() {
        computed = false;
    }

    private boolean fresh() {
        return computed && (lifetime == 0 || System.nanoTime() - computedAt < lifetime);
    }

}
