/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.objs;

import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2IntHashMap;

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
 * Races on {@link ConcurrentWeakObj2IntHashMap}. Most states start from a table of 8 slots holding keys 1 to 7 of {@link #KEYS}, so the
 * actors' inserts run into a growth and copy.
 */
public final class ConcurrentWeakObj2IntHashMapStress {

    /**
     * Shared key instances, so identity and equality agree.
     */
    static final String[] KEYS = new String[201];

    static {
        for (int i = 0; i < KEYS.length; i++) {
            KEYS[i] = "key" + i;
        }
    }

    private ConcurrentWeakObj2IntHashMapStress() { }

    static ConcurrentWeakObj2IntHashMap<String> nearlyFull() {
        ConcurrentWeakObj2IntHashMap<String> map = new ConcurrentWeakObj2IntHashMap<>(1);
        for (int k = 1; k <= 7; k++) {
            map.put(KEYS[k], k * 10);
        }
        return map;
    }

    @JCStressTest
    @Outcome(id = { "1, 2, 2", "2, 1, 2" }, expect = ACCEPTABLE, desc = "Both increments land")
    @State
    public static class AddAndGet {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = map.addAndGet(KEYS[100], 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = map.addAndGet(KEYS[100], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(KEYS[100]);
        }

    }

    @JCStressTest
    @Outcome(id = "1, 2, 9", expect = ACCEPTABLE, desc = "Both inserts survive the growth")
    @State
    public static class InsertDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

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
            r.r1 = map.get(KEYS[100]);
            r.r2 = map.get(KEYS[200]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "31, 10, 9", expect = ACCEPTABLE, desc = "The update and the inserts all survive the copy")
    @State
    public static class UpdateDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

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
            r.r1 = map.get(KEYS[3]);
            r.r2 = map.get(KEYS[1]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "40, 0, 8", expect = ACCEPTABLE, desc = "The removal survives the copy")
    @State
    public static class RemoveDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = map.remove(KEYS[4]);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r2 = map.get(KEYS[4]);
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "5, 9", expect = ACCEPTABLE, desc = "The revived entry survives the copy")
    @State
    public static class ReviveDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void revive() {
            map.remove(KEYS[4]);
            map.put(KEYS[4], 5);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(II_Result r) {
            r.r1 = map.get(KEYS[4]);
            r.r2 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1, 10", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2, 10", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsentDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = map.putIfAbsent(KEYS[100], 1);
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = map.putIfAbsent(KEYS[100], 2);
        }

        @Actor
        public void insert() {
            map.put(KEYS[150], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.get(KEYS[100]);
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "32, 9", expect = ACCEPTABLE, desc = "Both adds survive the copy")
    @State
    public static class AddsDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void first() {
            map.addAndGet(KEYS[3], 1);
        }

        @Actor
        public void second() {
            map.getAndAdd(KEYS[3], 1);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(II_Result r) {
            r.r1 = map.get(KEYS[3]);
            r.r2 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "1, 1, 2, 8", "2, 0, 2, 8" }, expect = ACCEPTABLE, desc = "Both adds land on one new entry")
    @State
    public static class AddsToAbsentKey {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = map.addAndGet(KEYS[100], 1);
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = map.getAndAdd(KEYS[100], 1);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.get(KEYS[100]);
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "1, 1, 0, 6", expect = ACCEPTABLE, desc = "Add, then remove")
    @Outcome(id = "1, 0, 1, 7", expect = ACCEPTABLE, desc = "Remove, then the add re-inserts")
    @State
    public static class AddVersusRemove {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        {
            map.remove(KEYS[7]);
            map.put(KEYS[100], 0);
        }

        @Actor
        public void add(IIII_Result r) {
            r.r1 = map.addAndGet(KEYS[100], 1);
        }

        @Actor
        public void remove(IIII_Result r) {
            r.r2 = map.remove(KEYS[100]);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.get(KEYS[100]);
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 60", expect = ACCEPTABLE, desc = "Entries being copied stay readable")
    @State
    public static class ReadExistingDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = map.get(KEYS[5]);
            r.r2 = map.get(KEYS[6]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 5, 6, 7", expect = ACCEPTABLE, desc = "The equal instance inserts first in its own slot")
    @Outcome(id = "6, 0, 5, 7", expect = ACCEPTABLE, desc = "The original instance revives its slot first")
    @State
    public static class EqualKeyVersusRevive {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();
        final String equal = new String(KEYS[4]);

        {
            map.remove(KEYS[4]);
        }

        @Actor
        public void equal(IIII_Result r) {
            r.r1 = map.put(equal, 5);
        }

        @Actor
        public void original(IIII_Result r) {
            r.r2 = map.put(KEYS[4], 6);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.get(KEYS[4]);
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 0, 2", expect = ACCEPTABLE, desc = "Remove, then put")
    @Outcome(id = "2, 50, 0", expect = ACCEPTABLE, desc = "Put, then remove")
    @State
    public static class RemoveVersusPut {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = map.remove(KEYS[5]);
        }

        @Actor
        public void put(III_Result r) {
            r.r2 = map.put(KEYS[5], 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(KEYS[5]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsent {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = map.putIfAbsent(KEYS[100], 1);
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = map.putIfAbsent(KEYS[100], 2);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = map.get(KEYS[100]);
        }

    }

    @JCStressTest
    @Outcome(id = "0, 70", expect = ACCEPTABLE, desc = "Reader runs before the insert")
    @Outcome(id = "42, 70", expect = ACCEPTABLE, desc = "Reader sees the insert")
    @State
    public static class ReadDuringGrowth {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void insert() {
            map.put(KEYS[100], 42);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = map.get(KEYS[100]);
            r.r2 = map.get(KEYS[7]);
        }

    }

    @JCStressTest
    @Outcome(id = { "50, 50", "50, 0", "50, 2", "0, 0", "0, 2", "2, 2" }, expect = ACCEPTABLE,
            desc = "Reads never go back to an older value")
    @State
    public static class ReinsertVersusRead {

        final ConcurrentWeakObj2IntHashMap<String> map = nearlyFull();

        @Actor
        public void reinsert() {
            map.remove(KEYS[5]);
            map.put(KEYS[5], 2);
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = map.get(KEYS[5]);
            r.r2 = map.get(KEYS[5]);
        }

    }

    /**
     * A key whose instances all share one probe chain.
     */
    record Collider(int id) {

        @Override
        public boolean equals(Object o) {
            return o instanceof Collider c && c.id == id;
        }

        @Override
        public int hashCode() {
            return 0;
        }

    }

    static final Collider A = new Collider(1);
    static final Collider B = new Collider(2);
    static final Collider C = new Collider(3);

    /**
     * Holds {@link #B} behind the retired slot of {@link #A}, so the next insert of a colliding key can take it over.
     */
    static ConcurrentWeakObj2IntHashMap<Collider> retiredAhead() {
        ConcurrentWeakObj2IntHashMap<Collider> map = new ConcurrentWeakObj2IntHashMap<>(16);
        map.put(A, 10);
        map.put(B, 20);
        map.remove(A);
        return map;
    }

    @JCStressTest
    @Outcome(id = "0, 1, 2, 0", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2, 0", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class TakeoverVersusClaim {

        final ConcurrentWeakObj2IntHashMap<Collider> map = retiredAhead();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = map.putIfAbsent(C, 1);
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = map.putIfAbsent(C, 2);
        }

        // A second slot of C would survive the removal
        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.size();
            map.remove(C);
            r.r4 = map.get(C);
        }

    }

    @JCStressTest
    @Outcome(id = "11, 0, 5, 2", expect = ACCEPTABLE, desc = "Update, then remove")
    @Outcome(id = "1, 1, 5, 3", expect = ACCEPTABLE, desc = "Remove, then the update re-inserts")
    @State
    public static class StaleWriterVersusTakeover {

        final ConcurrentWeakObj2IntHashMap<Collider> map;

        {
            map = new ConcurrentWeakObj2IntHashMap<>(16);
            map.put(A, 10);
            map.put(B, 20);
        }

        @Actor
        public void update(IIII_Result r) {
            r.r1 = map.addAndGet(A, 1);
        }

        @Actor
        public void replace() {
            map.remove(A);
            map.put(C, 5);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r2 = map.get(A);
            r.r3 = map.get(C);
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "10, 0", "10, 5", "0, 0", "0, 5" }, expect = ACCEPTABLE,
            desc = "Each key reads its own value or nothing")
    @State
    public static class ReadVersusTakeover {

        final ConcurrentWeakObj2IntHashMap<Collider> map;

        {
            map = new ConcurrentWeakObj2IntHashMap<>(16);
            map.put(A, 10);
            map.put(B, 20);
        }

        @Actor
        public void replace() {
            map.remove(A);
            map.put(C, 5);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = map.get(A);
            r.r2 = map.get(C);
        }

    }

}
