/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.objs;

import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2ObjHashMap;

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
 * Races on {@link ConcurrentWeakObj2ObjHashMap}. Most states start from a table of 8 slots holding keys 1 to 7 of
 * {@link #KEYS}, so the actors' inserts run into a growth and copy. Absent values read as {@code 0}.
 */
public final class ConcurrentWeakObj2ObjHashMapStress {

    /**
     * Shared key instances, so identity and equality agree.
     */
    static final String[] KEYS = new String[201];

    static {
        for (int i = 0; i < KEYS.length; i++) {
            KEYS[i] = "key" + i;
        }
    }

    private ConcurrentWeakObj2ObjHashMapStress() { }

    /**
     * Reports an absent value as {@code 0}.
     */
    static int v(Integer value) {
        return value == null ? 0 : value;
    }

    static ConcurrentWeakObj2ObjHashMap<String, Integer> nearlyFull() {
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        for (int k = 1; k <= 7; k++) {
            map.put(KEYS[k], k * 10);
        }
        return map;
    }

    @JCStressTest
    @Outcome(id = { "1, 2, 2", "2, 1, 2" }, expect = ACCEPTABLE, desc = "Both increments land")
    @State
    public static class AddAndGet {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = v(map.merge(KEYS[100], 1, Integer::sum));
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = v(map.merge(KEYS[100], 1, Integer::sum));
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = v(map.get(KEYS[100]));
        }

    }

    @JCStressTest
    @Outcome(id = "1, 2, 9", expect = ACCEPTABLE, desc = "Both inserts survive the growth")
    @State
    public static class InsertDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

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
            r.r1 = v(map.get(KEYS[100]));
            r.r2 = v(map.get(KEYS[200]));
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "31, 10, 9", expect = ACCEPTABLE, desc = "The update and the inserts all survive the copy")
    @State
    public static class UpdateDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void update() {
            map.merge(KEYS[3], 1, Integer::sum);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r1 = v(map.get(KEYS[3]));
            r.r2 = v(map.get(KEYS[1]));
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "40, 0, 8", expect = ACCEPTABLE, desc = "The removal survives the copy")
    @State
    public static class RemoveDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = v(map.remove(KEYS[4]));
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r2 = v(map.get(KEYS[4]));
            r.r3 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 0, 2", expect = ACCEPTABLE, desc = "Remove, then put")
    @Outcome(id = "2, 50, 0", expect = ACCEPTABLE, desc = "Put, then remove")
    @State
    public static class RemoveVersusPut {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void remove(III_Result r) {
            r.r1 = v(map.remove(KEYS[5]));
        }

        @Actor
        public void put(III_Result r) {
            r.r2 = v(map.put(KEYS[5], 2));
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = v(map.get(KEYS[5]));
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsent {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void first(III_Result r) {
            r.r1 = v(map.putIfAbsent(KEYS[100], 1));
        }

        @Actor
        public void second(III_Result r) {
            r.r2 = v(map.putIfAbsent(KEYS[100], 2));
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = v(map.get(KEYS[100]));
        }

    }

    @JCStressTest
    @Outcome(id = "0, 70", expect = ACCEPTABLE, desc = "Reader runs before the insert")
    @Outcome(id = "42, 70", expect = ACCEPTABLE, desc = "Reader sees the insert")
    @State
    public static class ReadDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void insert() {
            map.put(KEYS[100], 42);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = v(map.get(KEYS[100]));
            r.r2 = v(map.get(KEYS[7]));
        }

    }

    @JCStressTest
    @Outcome(id = { "50, 50", "50, 0", "50, 2", "0, 0", "0, 2", "2, 2" }, expect = ACCEPTABLE,
            desc = "Reads never go back to an older value")
    @State
    public static class ReinsertVersusRead {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void reinsert() {
            map.remove(KEYS[5]);
            map.put(KEYS[5], 2);
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = v(map.get(KEYS[5]));
            r.r2 = v(map.get(KEYS[5]));
        }

    }

    @JCStressTest
    @Outcome(id = { "0, 0, 1", "1, 0, 1" }, expect = ACCEPTABLE, desc = "The put survives the null mapping")
    @State
    public static class NullComputeVersusPut {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void compute(III_Result r) {
            r.r1 = v(map.computeIfAbsent(KEYS[100], _ -> null));
        }

        @Actor
        public void put(III_Result r) {
            r.r2 = v(map.put(KEYS[100], 1));
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(III_Result r) {
            r.r3 = v(map.get(KEYS[100]));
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
    static ConcurrentWeakObj2ObjHashMap<Collider, Integer> retiredAhead() {
        ConcurrentWeakObj2ObjHashMap<Collider, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(16);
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

        final ConcurrentWeakObj2ObjHashMap<Collider, Integer> map = retiredAhead();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = v(map.putIfAbsent(C, 1));
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = v(map.putIfAbsent(C, 2));
        }

        // A second slot of C would survive the removal
        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = map.size();
            map.remove(C);
            r.r4 = v(map.get(C));
        }

    }

    @JCStressTest
    @Outcome(id = "11, 0, 5, 2", expect = ACCEPTABLE, desc = "Update, then remove")
    @Outcome(id = "1, 1, 5, 3", expect = ACCEPTABLE, desc = "Remove, then the update re-inserts")
    @State
    public static class StaleWriterVersusTakeover {

        final ConcurrentWeakObj2ObjHashMap<Collider, Integer> map;

        {
            map = new ConcurrentWeakObj2ObjHashMap<>(16);
            map.put(A, 10);
            map.put(B, 20);
        }

        @Actor
        public void update(IIII_Result r) {
            r.r1 = v(map.merge(A, 1, Integer::sum));
        }

        @Actor
        public void replace() {
            map.remove(A);
            map.put(C, 5);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r2 = v(map.get(A));
            r.r3 = v(map.get(C));
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "11, 0, 10, 2", expect = ACCEPTABLE, desc = "Update, then remove")
    @Outcome(id = "0, 0, 10, 2", expect = ACCEPTABLE, desc = "Remove, then the update finds nothing")
    @State
    public static class StaleValueVersusTakeover {

        final ConcurrentWeakObj2ObjHashMap<Collider, Integer> map;

        {
            map = new ConcurrentWeakObj2ObjHashMap<>(16);
            map.put(A, 10);
            map.put(B, 20);
        }

        // C takes over A's slot with the same cached Integer, so a writer still holding it must not land on C
        @Actor
        public void update(IIII_Result r) {
            r.r1 = v(map.computeIfPresent(A, (_, v) -> v + 1));
        }

        @Actor
        public void replace() {
            map.remove(A);
            map.put(C, 10);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r2 = v(map.get(A));
            r.r3 = v(map.get(C));
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "10, 0, 10, 2", expect = ACCEPTABLE, desc = "Put, then remove")
    @Outcome(id = "0, 11, 10, 3", expect = ACCEPTABLE, desc = "Remove, then the put re-inserts")
    @State
    public static class StalePutVersusTakeover {

        final ConcurrentWeakObj2ObjHashMap<Collider, Integer> map;

        {
            map = new ConcurrentWeakObj2ObjHashMap<>(16);
            map.put(A, 10);
            map.put(B, 20);
        }

        @Actor
        public void update(IIII_Result r) {
            r.r1 = v(map.put(A, 11));
        }

        @Actor
        public void replace() {
            map.remove(A);
            map.put(C, 10);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r2 = v(map.get(A));
            r.r3 = v(map.get(C));
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "10, 0", "10, 5", "0, 0", "0, 5" }, expect = ACCEPTABLE,
            desc = "Each key reads its own value or nothing")
    @State
    public static class ReadVersusTakeover {

        final ConcurrentWeakObj2ObjHashMap<Collider, Integer> map;

        {
            map = new ConcurrentWeakObj2ObjHashMap<>(16);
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
            r.r1 = v(map.get(A));
            r.r2 = v(map.get(C));
        }

    }

    @JCStressTest
    @Outcome(id = "5, 9", expect = ACCEPTABLE, desc = "The key comes back in its old slot and survives the copy")
    @State
    public static class ReviveDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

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
            r.r1 = v(map.get(KEYS[4]));
            r.r2 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "0, 1, 1, 10", expect = ACCEPTABLE, desc = "First wins")
    @Outcome(id = "2, 0, 2, 10", expect = ACCEPTABLE, desc = "Second wins")
    @State
    public static class PutIfAbsentDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void first(IIII_Result r) {
            r.r1 = v(map.putIfAbsent(KEYS[100], 1));
        }

        @Actor
        public void second(IIII_Result r) {
            r.r2 = v(map.putIfAbsent(KEYS[100], 2));
        }

        @Actor
        public void insert() {
            map.put(KEYS[150], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = v(map.get(KEYS[100]));
            r.r4 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "32, 9", expect = ACCEPTABLE, desc = "Both increments survive the copy")
    @State
    public static class MergesDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void first() {
            map.merge(KEYS[3], 1, Integer::sum);
        }

        @Actor
        public void second() {
            map.merge(KEYS[3], 1, Integer::sum);
        }

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Arbiter
        public void check(II_Result r) {
            r.r1 = v(map.get(KEYS[3]));
            r.r2 = map.size();
        }

    }

    @JCStressTest
    @Outcome(id = "50, 60", expect = ACCEPTABLE, desc = "Entries being copied stay readable")
    @State
    public static class ReadExistingDuringGrowth {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();

        @Actor
        public void insert() {
            map.put(KEYS[100], 1);
            map.put(KEYS[200], 1);
        }

        @Actor
        public void read(II_Result r) {
            r.r1 = v(map.get(KEYS[5]));
            r.r2 = v(map.get(KEYS[6]));
        }

    }

    @JCStressTest
    @Outcome(id = "0, 5, 6, 7", expect = ACCEPTABLE, desc = "The equal instance inserts first in its own slot")
    @Outcome(id = "6, 0, 5, 7", expect = ACCEPTABLE, desc = "The original instance revives its slot first")
    @State
    public static class EqualKeyVersusRevive {

        final ConcurrentWeakObj2ObjHashMap<String, Integer> map = nearlyFull();
        final String equal = new String(KEYS[4]);

        {
            map.remove(KEYS[4]);
        }

        @Actor
        public void equal(IIII_Result r) {
            r.r1 = v(map.put(equal, 5));
        }

        @Actor
        public void original(IIII_Result r) {
            r.r2 = v(map.put(KEYS[4], 6));
        }

        @Arbiter
        public void check(IIII_Result r) {
            r.r3 = v(map.get(KEYS[4]));
            r.r4 = map.size();
        }

    }

}
