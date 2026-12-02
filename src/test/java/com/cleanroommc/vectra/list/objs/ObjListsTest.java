/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.objs;

import com.cleanroommc.vectra.Collect;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.weak.objs.StampedWeakObjList;
import com.cleanroommc.vectra.weak.objs.WeakObjArrayList;
import com.cleanroommc.vectra.weak.refs.StampedWeakRefList;
import com.cleanroommc.vectra.weak.refs.WeakRefArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObjListsTest {

    private static WeakReference<Object> addDropped(ObjSequence<Object> seq) {
        Object dropped = new Object();
        seq.add(dropped);
        return new WeakReference<>(dropped);
    }

    @ParameterizedTest
    @CsvSource({ "1, false, false", "2, false, true", "3, true, false", "4, true, true" })
    void matchesArrayList(long seed, boolean stamped, boolean reversed) {
        SplittableRandom random = new SplittableRandom(seed);
        ObjList<String> backing = stamped ? new StampedObjList<>() : new ObjArrayList<>();
        ObjList<String> list = reversed ? backing.reversed() : backing;
        List<String> ref = new ArrayList<>();
        for (int op = 0; op < 50_000; op++) {
            String v = String.valueOf(random.nextInt(64));
            switch (random.nextInt(11)) {
                case 0, 1 -> assertThat(list.add(v)).isEqualTo(ref.add(v));
                case 2 -> {
                    int i = random.nextInt(ref.size() + 1);
                    list.add(i, v);
                    ref.add(i, v);
                }
                case 3 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        assertThat(list.removeAt(i)).isEqualTo(ref.remove(i));
                    }
                }
                case 4 -> assertThat(list.remove(v)).isEqualTo(ref.remove(v));
                case 5 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        assertThat(list.set(i, v)).isEqualTo(ref.set(i, v));
                        assertThat(list.get(i)).isEqualTo(ref.get(i));
                    }
                }
                case 6 -> {
                    assertThat(list.indexOf(v)).isEqualTo(ref.indexOf(v));
                    assertThat(list.lastIndexOf(v)).isEqualTo(ref.lastIndexOf(v));
                    assertThat(list.contains(v)).isEqualTo(ref.contains(v));
                }
                case 7 -> {
                    int mod = random.nextInt(2, 9);
                    assertThat(list.removeIf(e -> e.hashCode() % mod == 0)).isEqualTo(ref.removeIf(e -> e.hashCode()
                                    % mod
                            == 0));
                }
                case 8 -> {
                    if (random.nextBoolean()) {
                        list.addFirst(v);
                        ref.addFirst(v);
                    } else {
                        list.addLast(v);
                        ref.addLast(v);
                    }
                }
                case 9 -> {
                    if (ref.isEmpty()) {
                        assertThatThrownBy(list::removeFirst).isInstanceOf(NoSuchElementException.class);
                    } else {
                        assertThat(list.first()).isEqualTo(ref.getFirst());
                        assertThat(list.last()).isEqualTo(ref.getLast());
                        boolean front = random.nextBoolean();
                        assertThat(front ? list.removeFirst() : list.removeLast()).isEqualTo(front
                                        ? ref.removeFirst()
                                        : ref.removeLast());
                    }
                }
                default -> {
                    Iterator<String> it = list.iterator();
                    for (String e : ref) {
                        assertThat(it.next()).isEqualTo(e);
                    }
                    assertThat(it.hasNext()).isFalse();
                }
            }
            if (ref.size() > 200) {
                list.clear();
                ref.clear();
            }
            assertThat(list.size()).isEqualTo(ref.size());
        }
        assertThat(list.asList()).isEqualTo(ref);
        assertThat(list.hashCode()).isEqualTo(ref.hashCode());
        assertThat(list.toArray()).containsExactly(ref.toArray());
        assertThat(list.stream().toList()).isEqualTo(ref);
        assertThat(list).isEqualTo(ObjList.copyOf(list));
    }

    @Test
    void iteratorRemove() {
        ObjArrayList<String> list = new ObjArrayList<>();
        for (String v : List.of("a", "b", "c", "d")) {
            list.add(v);
        }
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            if (!it.next().equals("c")) {
                it.remove();
            }
        }
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
        assertThat(list.asList()).containsExactly("c");
    }

    @Test
    void immutable() {
        ObjList<String> list = ObjList.of("a", "b", "a");
        assertThat(list.asList()).containsExactly("a", "b", "a");
        assertThat(list.lastIndexOf("a")).isEqualTo(2);
        assertThat(ObjList.copyOf(list)).isSameAs(list);
        assertThat(ObjList.<String>builder().add("a").add("b").add("a").build())
                .isEqualTo(list)
                .hasSameHashCodeAs(list);
        assertThat(list.reversed().asList()).containsExactly("a", "b", "a");
        assertThatThrownBy(() -> list.add("c")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> list.addFirst("c")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(list::removeLast).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ObjList.of("a", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ObjArrayList<String>().add(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void weakSequenceEnds() {
        for (ObjSequence<String> seq : List.<ObjSequence<String>>of(new WeakObjArrayList<>(), new WeakRefArrayList<>(),
                new StampedWeakObjList<>(), new StampedWeakRefList<>())) {
            assertThatThrownBy(seq::first).isInstanceOf(NoSuchElementException.class);
            assertThatThrownBy(seq::removeLast).isInstanceOf(NoSuchElementException.class);
            seq.add("b");
            seq.addFirst("a");
            seq.addLast("c");
            for (int i = 0; i < 20; i++) {
                seq.addFirst("x");
            }
            assertThat(seq.removeFirst()).isEqualTo("x");
            seq.removeIf("x"::equals);
            assertThat(seq.toArray()).containsExactly("a", "b", "c");
            assertThat(seq.first()).isEqualTo("a");
            assertThat(seq.last()).isEqualTo("c");
            assertThat(seq.removeLast()).isEqualTo("c");
            assertThat(seq.removeFirst()).isEqualTo("a");
            assertThat(seq.toArray()).containsExactly("b");
        }
    }

    @Test
    void weakSequenceEndsSkipClearedElements() throws InterruptedException {
        for (ObjSequence<Object> seq : List.<ObjSequence<Object>>of(new WeakObjArrayList<>(), new WeakRefArrayList<>(),
                new StampedWeakObjList<>(), new StampedWeakRefList<>())) {
            Object kept = new Object();
            WeakReference<Object> front = addDropped(seq);
            seq.add(kept);
            WeakReference<Object> back = addDropped(seq);
            Collect.awaitSize(() -> front.get() == null && back.get() == null ? 0 : 1, 0);
            assertThat(seq.first()).isSameAs(kept);
            assertThat(seq.last()).isSameAs(kept);
            assertThat(seq.removeLast()).isSameAs(kept);
            assertThat(seq.size()).isZero();
        }
    }

}
