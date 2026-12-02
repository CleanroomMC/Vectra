/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.lists;

import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.list.ints.StampedIntList;
import com.cleanroommc.vectra.list.longs.StampedLongList;
import com.cleanroommc.vectra.list.objs.StampedObjList;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.III_Result;
import org.openjdk.jcstress.infra.results.II_Result;
import org.openjdk.jcstress.infra.results.I_Result;
import org.openjdk.jcstress.infra.results.Z_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Bulk operations and snapshots of the stamped lists against writers.
 */
public final class StampedListStress {

    private StampedListStress() { }

    @JCStressTest
    @Outcome(id = "false", expect = ACCEPTABLE, desc = "The list never holds both values")
    @State
    public static class IntContainsAll {

        final StampedIntList list = new StampedIntList();

        public IntContainsAll() {
            list.add(1);
        }

        @Actor
        public void writer() {
            list.set(0, 2);
        }

        @Actor
        public void reader(Z_Result r) {
            r.r1 = list.containsAll(1, 2);
        }

    }

    @JCStressTest
    @Outcome(id = "false", expect = ACCEPTABLE, desc = "The list never holds both values")
    @State
    public static class LongContainsAll {

        final StampedLongList list = new StampedLongList();

        public LongContainsAll() {
            list.add(1);
        }

        @Actor
        public void writer() {
            list.set(0, 2);
        }

        @Actor
        public void reader(Z_Result r) {
            r.r1 = list.containsAll(1, 2);
        }

    }

    @JCStressTest
    @Outcome(id = "false", expect = ACCEPTABLE, desc = "The list never holds both values")
    @State
    public static class ObjContainsAll {

        static final ObjList<String> BOTH = ObjList.of("a", "b");

        final StampedObjList<String> list = new StampedObjList<>();

        public ObjContainsAll() {
            list.add("a");
        }

        @Actor
        public void writer() {
            list.set(0, "b");
        }

        @Actor
        public void reader(Z_Result r) {
            r.r1 = list.containsAll(BOTH);
        }

    }

    @JCStressTest
    @Outcome(id = { "1, 0, 0", "1, 2, 0", "1, 2, 3" }, expect = ACCEPTABLE, desc = "A prefix of the adds")
    @State
    public static class SnapshotThroughGrowth {

        final StampedIntList list = new StampedIntList(1);

        public SnapshotThroughGrowth() {
            list.add(1);
        }

        @Actor
        public void writer() {
            list.add(2);
            list.add(3);
        }

        @Actor
        public void reader(III_Result r) {
            int[] snapshot = list.toIntArray();
            r.r1 = snapshot[0];
            r.r2 = snapshot.length > 1 ? snapshot[1] : 0;
            r.r3 = snapshot.length > 2 ? snapshot[2] : 0;
        }

    }

    // Elements are their index plus one, 0 is null and -1 is out of bounds
    @JCStressTest
    @Outcome(id = { "2, 3", "2, -1", "3, -1" }, expect = ACCEPTABLE, desc = "Each read sees the list before or after")
    @State
    public static class ObjGetThroughShift {

        final StampedObjList<Integer> list = new StampedObjList<>();

        public ObjGetThroughShift() {
            list.add(1);
            list.add(2);
            list.add(3);
        }

        @Actor
        public void writer() {
            list.removeAt(0);
        }

        @Actor
        public void reader(II_Result r) {
            r.r1 = read(1);
            r.r2 = read(2);
        }

        private int read(int index) {
            try {
                Integer value = list.get(index);
                return value == null ? 0 : value;
            } catch (IndexOutOfBoundsException e) {
                return -1;
            }
        }

    }

    @JCStressTest
    @Outcome(id = { "0", "2" }, expect = ACCEPTABLE, desc = "The add lands before or after the whole removal")
    @State
    public static class RemoveAllAndAddAll {

        final StampedIntList list = new StampedIntList();

        public RemoveAllAndAddAll() {
            list.addAll(1, 2);
        }

        @Actor
        public void remover() {
            list.removeAll(1, 2);
        }

        @Actor
        public void adder() {
            list.addAll(1, 2);
        }

        @Arbiter
        public void check(I_Result r) {
            r.r1 = list.size();
        }

    }

}
