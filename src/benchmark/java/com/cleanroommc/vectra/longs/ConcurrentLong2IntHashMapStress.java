/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.longs;

import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2IntHashMap;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.III_Result;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Races on {@link ConcurrentLong2IntHashMap}. Most states start from a table of 8 slots holding keys 1 to 7, so the
 * actors' inserts run into a growth and copy.
 */
public final class ConcurrentLong2IntHashMapStress {

    /**
     * Packed block position style key that differs from the small keys only in its high bits.
     */
    static final long FAR = 3L << 38;

    private ConcurrentLong2IntHashMapStress() { }

    static ConcurrentLong2IntHashMap nearlyFull() {
        ConcurrentLong2IntHashMap map = new ConcurrentLong2IntHashMap(1);
        for (int k = 1; k <= 7; k++) {
            map.put(k, k * 10);
        }
        return map;
    }

    @JCStressTest
    @Outcome(id = { "1, 2, 2", "2, 1, 2" }, expect = ACCEPTABLE, desc = "Both increments land")
    @State
    public static class AddAndGet {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = map.addAndGet(FAR, 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = map.addAndGet(FAR, 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(FAR);
        }

    }

    @JCStressTest
    @Outcome(id = { "1, 2, 2", "2, 1, 2" }, expect = ACCEPTABLE, desc = "Both increments land")
    @State
    public static class AddAndGetZeroKey {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = map.addAndGet(0, 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = map.addAndGet(0, 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(0);
        }

    }

    @JCStressTest
    @Outcome(id = "1, 2, 9", expect = ACCEPTABLE, desc = "Both inserts survive the growth")
    @State
    public static class InsertDuringGrowth {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void first() {
            map.put(FAR, 1);
        }

        @Actor
        public void second() {
            map.put(FAR + 1, 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r1 = map.get(FAR);
            r.r2 = map.get(FAR + 1);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "31, 10, 9", expect = ACCEPTABLE, desc = "The update and the inserts all survive the copy")
    @State
    public static class UpdateDuringGrowth {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void update() {
            map.addAndGet(3, 1);
        }

        @Actor
        public void insert() {
            map.put(FAR, 1);
            map.put(FAR + 1, 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r1 = map.get(3);
            r.r2 = map.get(1);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "40, 0, 8", expect = ACCEPTABLE, desc = "The removal survives the copy")
    @State
    public static class RemoveDuringGrowth {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = map.remove(4);
        }

        @Actor
        public void insert() {
            map.put(FAR, 1);
            map.put(FAR + 1, 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r2 = map.get(4);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 0, 2", expect = ACCEPTABLE, desc = "Remove, then put")
    @Outcome(id = "2, 50, 0", expect = ACCEPTABLE, desc = "Put, then remove")
    @State
    public static class RemoveVersusPut {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = map.remove(5);
        }

        @Actor
        public void put(III_Result r) {
            r.r2 = map.put(5, 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(5);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsent {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = map.putIfAbsent(FAR, 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = map.putIfAbsent(FAR, 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(FAR);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 70", expect = ACCEPTABLE, desc = "Reader runs before the insert")
    @Outcome(id = "42, 70", expect = ACCEPTABLE, desc = "Reader sees the insert")
    @State
    public static class ReadDuringGrowth {

        final ConcurrentLong2IntHashMap map = nearlyFull();

        @Actor
        public void insert() {
            map.put(FAR, 42);
            map.put(FAR + 1, 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = map.get(FAR);
            r.r2 = map.get(7);
        }

    }

}
