/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;

/**
 * The keys a thread holds while it runs mapping functions on them.
 *
 * <p>A table marks a held slot, so readers pass it and other writers of the key wait. A mapping function that writes
 * its own key has to throw instead of waiting for itself. A slot with spare room records its holder, which is cheapest.
 * For other tables this class remembers what the current thread holds.
 */
public final class Reservation {

    private static final ThreadLocal<Reservation> HELD = ThreadLocal.withInitial(Reservation::new);

    private static final int SPINS = 1024;
    private static final int YIELDS = 64;
    // A sleep of about a millisecond
    private static final int MAX_SHIFT = 20;

    // A stack, since reservations nest like the calls that take them
    private Object[] maps = new Object[4];
    private Object[] keys = new Object[4];
    private long[] bits = new long[4];
    private int depth;

    private Reservation() { }

    /**
     * Records that the current thread holds {@code key} until it calls {@link #release} on the result.
     */
    public static Reservation hold(Object map, Object key) {
        Reservation held = HELD.get();
        held.push(map, key, 0);
        return held;
    }

    public static Reservation hold(Object map, long key) {
        Reservation held = HELD.get();
        held.push(map, null, key);
        return held;
    }

    /**
     * Pauses a writer that found {@code key} held.
     *
     * @param spins how many times the caller has paused so far
     * @throws IllegalStateException if the current thread is the holder
     */
    public static void await(Object map, Object key, int spins) {
        if (spins == 0) {
            HELD.get().check(map, key, 0);
        }
        pause(spins);
    }

    public static void await(Object map, long key, int spins) {
        if (spins == 0) {
            HELD.get().check(map, null, key);
        }
        pause(spins);
    }

    /**
     * Pauses a writer that found a key held in a slot which records the holder.
     *
     * @param own   whether the slot records the current thread
     * @param spins how many times the caller has paused so far
     * @throws IllegalStateException if the current thread is the holder
     */
    public static void await(boolean own, int spins) {
        if (own) {
            throw recursion();
        }
        pause(spins);
    }

    /**
     * Returns the current thread's id cut down to the bits of {@code field}, for a slot that records its holder.
     */
    public static long owner(long field) {
        return Thread.currentThread().threadId() << Long.numberOfTrailingZeros(field) & field;
    }

    // Mapping functions can run for long, so a waiter ends up sleeping
    static void pause(int spins) {
        if (spins < SPINS) {
            Thread.onSpinWait();
        } else if (spins < SPINS + YIELDS) {
            Thread.yield();
        } else {
            LockSupport.parkNanos(1L << Math.min(MAX_SHIFT, 10 + spins - SPINS - YIELDS));
        }
    }

    static IllegalStateException recursion() {
        return new IllegalStateException("Recursive update");
    }

    /**
     * Drops the latest hold.
     */
    public void release() {
        int top = --depth;
        maps[top] = null;
        keys[top] = null;
    }

    private void push(Object map, Object key, long primitive) {
        if (depth == maps.length) {
            maps = Arrays.copyOf(maps, depth * 2);
            keys = Arrays.copyOf(keys, depth * 2);
            bits = Arrays.copyOf(bits, depth * 2);
        }
        maps[depth] = map;
        keys[depth] = key;
        bits[depth] = primitive;
        depth++;
    }

    private void check(Object map, Object key, long primitive) {
        for (int i = 0; i < depth; i++) {
            if (maps[i] == map && keys[i] == key && bits[i] == primitive) {
                throw recursion();
            }
        }
    }

}
