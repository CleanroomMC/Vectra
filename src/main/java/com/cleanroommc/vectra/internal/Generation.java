/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * One table of an open-addressing concurrent map, and the resize protocol the concurrent maps share. Subclasses hold
 * the slot arrays, copy slots into the next table, and reach the map that owns the table.
 *
 * <p>Growth links a larger table after the current one. Threads that run into a copy help finish it in chunks. The
 * thread that counts the last copied slot makes the next table current.
 *
 * <p>The protocol is not lock-free. Threads that need a larger table wait for the one that allocates it, and a map
 * whose slots carry a lock cannot copy a slot until its writer unlocks it. A copier may wait for another
 * thread to finish a slot or chunk it has claimed.
 *
 * @param <T> the concrete table type
 */
public abstract class Generation<T extends Generation<T>> {

    protected static final int CHUNK = 1024;
    private static final VarHandle NEXT;

    static {
        try {
            NEXT = MethodHandles.lookup().findVarHandle(Generation.class, "next", Generation.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public final int mask;

    /**
     * Number of used slots past which this table grows.
     */
    public final int fill;
    public final LongAdder used = new LongAdder();
    private final boolean sparse;
    private final AtomicInteger claimed = new AtomicInteger();
    private final AtomicInteger copied = new AtomicInteger();
    private final AtomicBoolean growing = new AtomicBoolean();

    public volatile T next;

    protected Generation(int capacity) {
        this(capacity, false);
    }

    /**
     * Creates a table of {@code capacity} slots.
     *
     * @param capacity the number of slots
     * @param sparse whether the table fills as {@link Linear#sparseMaxFill} allows instead of {@link Linear#maxFill}
     */
    protected Generation(int capacity, boolean sparse) {
        mask = capacity - 1;
        this.sparse = sparse;
        fill = sparse ? Linear.sparseMaxFill(capacity) : Linear.maxFill(capacity);
    }

    /**
     * Moves past this table when it cannot take a key, starting a copy if there is none and finishing the copy. New
     * keys only enter the next table once it is current, so the copy always has room.
     */
    public final T advance() {
        if (next == null) {
            grow();
        }
        boolean claimed;
        do {
            claimed = helpCopy();
        } while (claimed);
        if (current() == this) {
            finishCopy();
        }
        return next;
    }

    /**
     * Links a larger table after this one. Only the current table grows, so a newer table first waits for the copy
     * into it to finish, helping with all of it.
     *
     * <p>One thread allocates the table while the others wait for it. Racing allocations of a large table can exhaust
     * the heap. If the allocation fails, a waiting thread takes over.
     */
    public final void grow() {
        for (T top; (top = current()) != this && top.next != null;) {
            top.finishCopy();
        }
        if (next != null) {
            return;
        }
        int capacity = mask + 1;
        int maxCapacity = maxCapacity();
        long live = Math.clamp(live(), 0, maxCapacity / 4);

        // Claims can overshoot the fill limit. Doubling that overshoot would round up two capacity steps.
        int needed = (int) Math.min(live, fill) * 2;
        int target = Math.max(capacity, sparse ? Linear.sparseCapacityFor(needed) : Linear.capacityFor(needed));
        if (target > maxCapacity) {
            throw new IllegalStateException("Map is full");
        }
        while (!growing.compareAndSet(false, true)) {
            for (int spins = 0; next == null && growing.get(); spins++) {
                Spin.backOff(spins);
            }
            if (next != null) {
                return;
            }
        }
        try {
            NEXT.setRelease(this, create(target));
        } finally {
            if (next == null) {
                growing.set(false);
            }
        }
    }

    /**
     * Counts {@code count} slots as copied, and makes the next table current once every slot is counted.
     *
     * @param count the number of slots this caller copied
     */
    public final void copied(int count) {
        if (count > 0 && copied.addAndGet(count) == mask + 1) {
            promote();
        }
    }

    /**
     * Finishes any copy in progress and returns the current table.
     */
    public final T settle() {
        for (;;) {
            T t = current();
            if (t.next == null) {
                return t;
            }
            t.finishCopy();
        }
    }

    /**
     * Returns the current table of the owning map.
     */
    protected abstract T current();

    /**
     * Makes {@link #next} the current table of the owning map, unless another thread already did.
     */
    protected abstract void promote();

    protected abstract T create(int capacity);

    /**
     * Copies slots {@code start} to {@code end} into {@link #next}. Returns how many of them this call left dead.
     */
    protected abstract int copyRange(int start, int end);

    /**
     * Returns the owning map's entry count, which may be stale or briefly negative under contention.
     */
    protected abstract long live();

    protected abstract int maxCapacity();

    /**
     * Copies every slot and makes the next table current. Each slot is copied by whichever thread gets to it first,
     * so this finishes without waiting on chunks other threads hold. It stops once every slot is counted, so late
     * helpers skip the scan.
     */
    final void finishCopy() {
        int capacity = mask + 1;
        for (int start = 0; start < capacity && copied.get() < capacity; start += CHUNK) {
            copied(copyRange(start, Math.min(start + CHUNK, capacity)));
        }
        promote();
    }

    /**
     * Copies one unclaimed chunk. Returns {@code false} once every chunk is claimed.
     */
    private boolean helpCopy() {
        int capacity = mask + 1;
        if (claimed.get() >= capacity) {
            return false;
        }
        int start = claimed.getAndAdd(CHUNK);
        if (start >= capacity) {
            return false;
        }
        copied(copyRange(start, Math.min(start + CHUNK, capacity)));
        return true;
    }

}
