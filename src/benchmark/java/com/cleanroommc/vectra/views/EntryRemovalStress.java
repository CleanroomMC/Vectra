/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.views;

import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2LongHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2IntHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2LongHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ObjHashMap;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZII_Result;

import java.util.Map;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Removing an entry through a JDK view against an update of its value. One map per slot design.
 */
public final class EntryRemovalStress {

    private EntryRemovalStress() { }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Int2Int {

        final ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap(1);
        final Map<?, ?> view = map.asMap();

        public Int2Int() {
            map.incrementAndGet(7);
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry(7, 1));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.incrementAndGet(7);
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get(7);
        }

    }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Int2Long {

        final ConcurrentInt2LongHashMap map = new ConcurrentInt2LongHashMap(1);
        final Map<?, ?> view = map.asMap();

        public Int2Long() {
            map.incrementAndGet(7);
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry(7, 1L));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.incrementAndGet(7);
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get(7);
        }

    }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Int2Obj {

        final ConcurrentInt2ObjHashMap<Integer> map = new ConcurrentInt2ObjHashMap<>(1);
        final Map<?, ?> view = map.asMap();

        public Int2Obj() {
            map.merge(7, 1, Integer::sum);
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry(7, 1));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.merge(7, 1, Integer::sum);
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get(7);
        }

    }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Obj2Int {

        final ConcurrentObj2IntHashMap<String> map = new ConcurrentObj2IntHashMap<>(1);
        final Map<?, ?> view = map.asMap();

        public Obj2Int() {
            map.incrementAndGet("key");
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry("key", 1));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.incrementAndGet("key");
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get("key");
        }

    }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Obj2Long {

        final ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>(1);
        final Map<?, ?> view = map.asMap();

        public Obj2Long() {
            map.incrementAndGet("key");
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry("key", 1L));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.incrementAndGet("key");
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get("key");
        }

    }

    @JCStressTest
    @Outcome(id = "true, 1, 1", expect = ACCEPTABLE, desc = "Removed, then counted from zero")
    @Outcome(id = "false, 2, 2", expect = ACCEPTABLE, desc = "Counted first, so the value no longer matched")
    @State
    public static class Obj2Obj {

        final ConcurrentObj2ObjHashMap<String, Integer> map = new ConcurrentObj2ObjHashMap<>(1);
        final Map<?, ?> view = map.asMap();

        public Obj2Obj() {
            map.merge("key", 1, Integer::sum);
        }

        @Actor
        public void remover(ZII_Result r) {
            r.r1 = view.entrySet().remove(Map.entry("key", 1));
        }

        @Actor
        public void counter(ZII_Result r) {
            r.r2 = (int) map.merge("key", 1, Integer::sum);
        }

        @Arbiter
        public void check(ZII_Result r) {
            r.r3 = (int) map.get("key");
        }

    }

}
