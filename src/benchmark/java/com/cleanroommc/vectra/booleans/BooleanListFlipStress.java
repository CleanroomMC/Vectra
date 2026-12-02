/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.booleans;

import com.cleanroommc.vectra.list.booleans.StampedBooleanList;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZZ_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

@JCStressTest
@Outcome(id = { "true, false, false", "false, true, false" }, expect = ACCEPTABLE, desc = "Both flips took effect")
@State
public class BooleanListFlipStress {

    private final StampedBooleanList list = new StampedBooleanList();

    public BooleanListFlipStress() {
        list.add(false);
    }

    @Actor
    public void first(ZZZ_Result r) {
        r.r1 = list.flip(0);
    }

    @Actor
    public void second(ZZZ_Result r) {
        r.r2 = list.flip(0);
    }

    @Arbiter
    public void check(ZZZ_Result r) {
        r.r3 = list.get(0);
    }

}
