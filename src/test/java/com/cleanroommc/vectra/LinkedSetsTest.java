/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.ints.IntLinkedSet;
import com.cleanroommc.vectra.set.longs.LongLinkedSet;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LinkedSetsTest {

    @Test
    void intMatchesLinkedHashSet() {
        SplittableRandom random = new SplittableRandom(1);
        IntLinkedSet set = new IntLinkedSet(0);
        LinkedHashSet<Integer> ref = new LinkedHashSet<>();
        for (int op = 0; op < 80_000; op++) {
            if (op % 1000 == 999) {
                set.trimToSize();
            }
            int v = Keys.nextInt(random, random.nextBoolean() ? 40 : 4000);
            switch (random.nextInt(10)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.removeValue(v)).isEqualTo(ref.remove(v));
                case 5 -> assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                case 6 -> {
                    assertThat(set.moveToFirst(v)).isEqualTo(ref.contains(v));
                    if (ref.contains(v)) {
                        ref.addFirst(v);
                    }
                }
                case 7 -> {
                    if (!ref.isEmpty()) {
                        if (random.nextBoolean()) {
                            assertThat(set.removeFirstInt()).isEqualTo(ref.removeFirst());
                        } else {
                            assertThat(set.reversed().removeFirstInt()).isEqualTo(ref.removeLast());
                        }
                    }
                }
                case 8 -> {
                    if (random.nextInt(40) == 0) {
                        boolean descending = random.nextBoolean();
                        IntIterator it = descending ? set.reversed().iterator() : set.iterator();
                        Iterator<Integer> refIt = (descending ? ref.reversed() : ref).iterator();
                        while (it.hasNext()) {
                            int e = it.nextInt();
                            assertThat(e).isEqualTo(refIt.next());
                            if (random.nextBoolean()) {
                                it.remove();
                                refIt.remove();
                            }
                        }
                        assertThat(refIt.hasNext()).isFalse();
                    }
                }
                default -> {
                    if (random.nextInt(4000) == 0) {
                        set.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(set.firstInt()).isEqualTo(ref.getFirst());
                assertThat(set.lastInt()).isEqualTo(ref.getLast());
            }
        }
        assertThat(set.intStream().boxed().toList()).isEqualTo(List.copyOf(ref));
        assertThat(set.reversed().toIntArray()).isEqualTo(ref.reversed().stream().mapToInt(i -> i).toArray());
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set).isEqualTo(new IntHashSet(set)).hasSameHashCodeAs(new IntHashSet(set));
        assertThat(set.toString()).isEqualTo(ref.toString());
    }

    @Test
    void longAndObj() {
        SplittableRandom random = new SplittableRandom(2);
        LongLinkedSet longs = new LongLinkedSet();
        LinkedHashSet<Long> longRef = new LinkedHashSet<>();
        ObjLinkedSet<Keys.Collider> objs = new ObjLinkedSet<>(0);
        LinkedHashSet<Keys.Collider> objRef = new LinkedHashSet<>();
        for (int op = 0; op < 40_000; op++) {
            long v = Keys.nextLong(random, 2000);
            Keys.Collider c = new Keys.Collider(random.nextInt(300), 5);
            if (random.nextInt(3) == 0) {
                assertThat(longs.removeValue(v)).isEqualTo(longRef.remove(v));
                assertThat(objs.remove(c)).isEqualTo(objRef.remove(c));
            } else {
                assertThat(longs.add(v)).isEqualTo(longRef.add(v));
                assertThat(objs.add(c)).isEqualTo(objRef.add(c));
            }
            if (random.nextInt(10) == 0 && objs.moveToLast(c)) {
                objRef.addLast(c);
            }
            if (random.nextInt(200) == 0) {
                Iterator<Keys.Collider> it = objs.iterator();
                Iterator<Keys.Collider> refIt = objRef.iterator();
                while (it.hasNext()) {
                    assertThat(it.next()).isEqualTo(refIt.next());
                    if (random.nextBoolean()) {
                        it.remove();
                        refIt.remove();
                    }
                }
            }
        }
        assertThat(longs.longStream().boxed().toList()).isEqualTo(List.copyOf(longRef));
        List<Keys.Collider> seen = new ArrayList<>();
        objs.reversed().forEach(seen::add);
        assertThat(seen).isEqualTo(List.copyOf(objRef.reversed()));
        assertThat(objs.stream().toList()).isEqualTo(List.copyOf(objRef));
        assertThat(objs.asSet()).isEqualTo(objRef);
    }

    @Test
    void contracts() {
        IntLinkedSet set = new IntLinkedSet();
        assertThatThrownBy(set::firstInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(set::removeLastInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> new ObjLinkedSet<String>().add(null)).isInstanceOf(NullPointerException.class);
        set.addAll(3, 0, 1, 3);
        assertThat(set.toString()).isEqualTo("[3, 0, 1]");
        assertThat(set.reversed().toString()).isEqualTo("[1, 0, 3]");
        assertThat(set.reversed().reversed()).isSameAs(set);
        assertThat(new IntLinkedSet(set)).isEqualTo(set);
    }

}
