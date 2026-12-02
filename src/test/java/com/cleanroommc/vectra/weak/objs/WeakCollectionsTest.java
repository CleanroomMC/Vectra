/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.objs;

import com.cleanroommc.vectra.Collect;
import com.cleanroommc.vectra.Keys.Collider;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObjHashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.ref.Reference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WeakCollectionsTest {

    private static ObjSet<Collider> newSet(boolean concurrent) {
        return concurrent ? new ConcurrentWeakObjHashSet<>() : new WeakObjHashSet<>();
    }

    /**
     * Elements are fresh instances, held strongly by the reference set, so nothing is cleared.
     */
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void setMatchesHashSet(boolean concurrent) {
        SplittableRandom random = new SplittableRandom(1);
        ObjSet<Collider> set = newSet(concurrent);
        Set<Collider> ref = new HashSet<>();
        for (int op = 0; op < 50_000; op++) {
            Collider e = new Collider(random.nextInt(500), 7);
            switch (random.nextInt(6)) {
                case 0, 1 -> assertThat(set.add(e)).isEqualTo(ref.add(e));
                case 2 -> assertThat(set.remove(e)).isEqualTo(ref.remove(e));
                case 3 -> assertThat(set.contains(e)).isEqualTo(ref.contains(e));
                case 4 -> {
                    if (random.nextInt(50) == 0) {
                        for (Iterator<Collider> it = set.iterator(); it.hasNext();) {
                            Collider next = it.next();
                            assertThat(ref).contains(next);
                            if ((next.id() & 1) == 0) {
                                it.remove();
                                ref.remove(next);
                            }
                        }
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(x -> x.id() % mod == 0)).isEqualTo(ref.removeIf(x -> x.id() % mod
                                == 0));
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.size());
        }
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set.hashCode()).isEqualTo(ref.hashCode());
        assertThat(set.stream().toList()).containsExactlyInAnyOrderElementsOf(ref);
        assertThat(set).isEqualTo(new WeakObjHashSet<>(set));
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void setDropsClearedElements(boolean concurrent) throws InterruptedException {
        ObjSet<Collider> set = newSet(concurrent);
        List<Collider> kept = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Collider e = new Collider(i, 7);
            set.add(e);
            if (i % 10 == 0) {
                kept.add(e);
            }
        }
        Collect.awaitSize(set::size, kept.size());
        assertThat(set.stream().toList()).containsExactlyInAnyOrderElementsOf(kept);
    }

    @Test
    void concurrentSetAddHasOneWinner() throws InterruptedException {
        ConcurrentWeakObjHashSet<Collider> set = new ConcurrentWeakObjHashSet<>();
        Collider[] elements = new Collider[10_000];
        for (int i = 0; i < elements.length; i++) {
            elements[i] = new Collider(i, 64);
        }
        int[] wins = new int[elements.length];
        concurrently(_ -> {
            for (int i = 0; i < elements.length; i++) {
                if (set.add(elements[i])) {
                    synchronized (wins) {
                        wins[i]++;
                    }
                }
            }
        });
        assertThat(wins).containsOnly(1);
    }

    @Test
    void listKeepsOrderAndDuplicates() {
        WeakObjArrayList<String> list = new WeakObjArrayList<>();
        String copy = new String("a");
        list.add("a");
        list.add("b");
        list.add(copy);
        assertThat(list.stream().toList()).containsExactly("a", "b", "a");
        assertThat(list.remove(new String("a"))).isTrue();
        assertThat(list.stream().toList()).containsExactly("b", "a");
        assertThat(list.contains("b")).isTrue();
        assertThat(list.remove("c")).isFalse();
        assertThat(list.toString()).isEqualTo("[b, a]");
        assertThatThrownBy(() -> list.add(null)).isInstanceOf(NullPointerException.class);
        Reference.reachabilityFence(copy);
    }

    @Test
    void listIteratorRemoves() {
        WeakObjArrayList<Integer> list = new WeakObjArrayList<>(0);
        Integer[] values = new Integer[100];
        for (int i = 0; i < values.length; i++) {
            values[i] = 1000 + i;
            list.add(values[i]);
        }
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) {
            if (it.next() % 3 == 0) {
                it.remove();
            }
        }
        assertThat(list.stream().toList()).isEqualTo(Arrays.stream(values).filter(v -> v % 3 != 0).toList());
        assertThat(list.removeIf(v -> v % 2 == 0)).isTrue();
        assertThat(list.stream().toList()).isEqualTo(Arrays.stream(values)
                        .filter(v -> v % 3 != 0 && v % 2 != 0)
                        .toList());
        assertThatThrownBy(list.iterator()::remove).isInstanceOf(IllegalStateException.class);
        list.clear();
        assertThat(list.isEmpty()).isTrue();
        Reference.reachabilityFence(values);
    }

    @Test
    void listDropsClearedElementsInOrder() throws InterruptedException {
        WeakObjArrayList<Collider> list = new WeakObjArrayList<>();
        List<Collider> kept = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Collider e = new Collider(i, 7);
            list.add(e);
            if (i % 10 == 0) {
                kept.add(e);
            }
        }
        Collect.awaitSize(list::size, kept.size());
        assertThat(list.stream().toList()).isEqualTo(kept);
        List<Collider> seen = new ArrayList<>();
        list.forEach(seen::add);
        assertThat(seen).isEqualTo(kept);
    }

}
