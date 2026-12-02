/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.refs;

import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2LongHashMap;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.IIII_Result;
import org.openjdk.jcstress.infra.results.III_Result;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Races on {@link ConcurrentWeakRef2LongHashMap}. Most states start from a table of 8 slots holding keys 1 to 7 of {@link #KEYS}, so the
 * actors' inserts run into a growth and copy.
 */
public final class ConcurrentWeakRef2LongHashMapStress {

    /**
     * Shared key instances, so identity and equality agree.
     */
    static final String[] KEYS = new String[201];

    static {
        for (int i = 0; i < KEYS.length; i++) {
            KEYS[i] = "key" + i;
        }
    }

    private ConcurrentWeakRef2LongHashMapStress() { }

    static ConcurrentWeakRef2LongHashMap<String> nearlyFull() {
        ConcurrentWeakRef2LongHashMap<String> map = new ConcurrentWeakRef2LongHashMap<>(1);
        for (int k = 1; k <= 7; k++) {
            map.put(KEYS[k], k * 10);
        }
        return map;
    }

    /**
     * Leaves the slot of {@code KEYS[1]} retired, so the next insert of it can take the slot over.
     */
    static ConcurrentWeakRef2LongHashMap<String> retired() {
        ConcurrentWeakRef2LongHashMap<String> map = new ConcurrentWeakRef2LongHashMap<>(16);
        map.put(KEYS[1], 10);
        map.remove(KEYS[1]);
        return map;
    }

    @JCStressTest
    @Outcome(id = { "1, 2, 2", "2, 1, 2" }, expect = ACCEPTABLE, desc = "Both increments land")
    @State
    public static class AddAndGet {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = (int) map.addAndGet(KEYS[100], 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = (int) map.addAndGet(KEYS[100], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = (int) map.get(KEYS[100]);
        }

    }

    @JCStressTest
    @Outcome(id = "1, 2, 9", expect = ACCEPTABLE, desc = "Both inserts survive the growth")
    @State
    public static class InsertDuringGrowth {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void first() {
            map.put(KEYS[100], 1);
        }

        @Actor
        public void second() {
            map.put(KEYS[200], 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r1 = (int) map.get(KEYS[100]);
            r.r2 = (int) map.get(KEYS[200]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "31, 10, 9", expect = ACCEPTABLE, desc = "The update and the inserts all survive the copy")
    @State
    public static class UpdateDuringGrowth {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void update() {
            map.addAndGet(KEYS[3], 1);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r1 = (int) map.get(KEYS[3]);
            r.r2 = (int) map.get(KEYS[1]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "40, 0, 8", expect = ACCEPTABLE, desc = "The removal survives the copy")
    @State
    public static class RemoveDuringGrowth {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = (int) map.remove(KEYS[4]);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r2 = (int) map.get(KEYS[4]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 0, 2", expect = ACCEPTABLE, desc = "Remove, then put")
    @Outcome(id = "2, 50, 0", expect = ACCEPTABLE, desc = "Put, then remove")
    @State
    public static class RemoveVersusPut {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = (int) map.remove(KEYS[5]);
        }

        @Actor
        public void put(III_Result r) {
            r.r2 = (int) map.put(KEYS[5], 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = (int) map.get(KEYS[5]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsent {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = (int) map.putIfAbsent(KEYS[100], 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = (int) map.putIfAbsent(KEYS[100], 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = (int) map.get(KEYS[100]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 70", expect = ACCEPTABLE, desc = "Reader runs before the insert")
    @Outcome(id = "42, 70", expect = ACCEPTABLE, desc = "Reader sees the insert")
    @State
    public static class ReadDuringGrowth {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void insert() {
            map.put(KEYS[100], 42);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = (int) map.get(KEYS[100]);
            r.r2 = (int) map.get(KEYS[7]);
        }

    }

    @JCStressTest
    @Outcome(id = { "50, 50", "50, 0", "50, 2", "0, 0", "0, 2", "2, 2" }, expect = ACCEPTABLE,
            desc = "Reads never go back to an older value")
    @State
    public static class ReinsertVersusRead {

        final ConcurrentWeakRef2LongHashMap<String> map = nearlyFull();

        @Actor
        public void reinsert() {
            map.remove(KEYS[5]);
            map.put(KEYS[5], 2);
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = (int) map.get(KEYS[5]);
            r.r2 = (int) map.get(KEYS[5]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1, 0", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 1, 0", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class TakeoverVersusClaim {

        final ConcurrentWeakRef2LongHashMap<String> map = retired();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = (int) map.putIfAbsent(KEYS[1], 1);
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = (int) map.putIfAbsent(KEYS[1], 2);
        }

        // A second slot of the key would survive the removal
        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.size();
            map.remove(KEYS[1]);
            r.r4 = (int) map.get(KEYS[1]);
        }

    }

    @JCStressTest
    @Outcome(id = "11, 5, 1", expect = ACCEPTABLE, desc = "Update, then remove and put")
    @Outcome(id = "1, 5, 1", expect = ACCEPTABLE, desc = "Remove, then the update re-inserts, then put")
    @Outcome(id = "6, 6, 1", expect = ACCEPTABLE, desc = "Remove and put, then update")
    @State
    public static class StaleWriterVersusTakeover {

        final ConcurrentWeakRef2LongHashMap<String> map = new ConcurrentWeakRef2LongHashMap<>(16);

        {
            map.put(KEYS[1], 10);
        }

        @Actor
        public void update(III_Result r) {
            r.r1 = (int) map.addAndGet(KEYS[1], 1);
        }

        @Actor
        public void reinsert() {
            map.remove(KEYS[1]);
            map.put(KEYS[1], 5);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r2 = (int) map.get(KEYS[1]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "10, 10", "10, 0", "10, 5", "0, 0", "0, 5", "5, 5" }, expect = ACCEPTABLE,
            desc = "Reads never go back to an older value")
    @State
    public static class ReadVersusTakeover {

        final ConcurrentWeakRef2LongHashMap<String> map = new ConcurrentWeakRef2LongHashMap<>(16);

        {
            map.put(KEYS[1], 10);
        }

        @Actor
        public void reinsert() {
            map.remove(KEYS[1]);
            map.put(KEYS[1], 5);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = (int) map.get(KEYS[1]);
            r.r2 = (int) map.get(KEYS[1]);
        }

    }

}
