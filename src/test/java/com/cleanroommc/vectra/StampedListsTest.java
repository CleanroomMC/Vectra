/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.list.ints.StampedIntList;
import com.cleanroommc.vectra.list.longs.LongArrayList;
import com.cleanroommc.vectra.list.longs.StampedLongList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StampedListsTest {

    @ParameterizedTest
    @ValueSource(longs = { 1, 2, 3 })
    void primitivesMatchArrayList(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        IntList ints = IntList.concurrent();
        LongList longs = LongList.concurrent(0);
        List<Integer> ref = new ArrayList<>();
        for (int op = 0; op < 50_000; op++) {
            int v = random.nextInt(64);
            switch (random.nextInt(8)) {
                case 0, 1 -> {
                    ints.add(v);
                    longs.add(v);
                    ref.add(v);
                }
                case 2 -> {
                    int i = random.nextInt(ref.size() + 1);
                    ints.add(i, v);
                    longs.add(i, v);
                    ref.add(i, v);
                }
                case 3 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        int old = ref.remove(i);
                        assertThat(ints.removeAt(i)).isEqualTo(old);
                        assertThat(longs.removeAt(i)).isEqualTo(old);
                    }
                }
                case 4 -> {
                    boolean removed = ref.remove((Integer) v);
                    assertThat(ints.removeValue(v)).isEqualTo(removed);
                    assertThat(longs.removeValue(v)).isEqualTo(removed);
                }
                case 5 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        int old = ref.set(i, ref.get(i) + v);
                        assertThat(ints.getAndAdd(i, v)).isEqualTo(old);
                        assertThat(longs.addAndGet(i, v)).isEqualTo(old + v);
                        assertThat(ints.get(i)).isEqualTo(ref.get(i));
                    }
                }
                case 6 -> {
                    assertThat(ints.indexOf(v)).isEqualTo(ref.indexOf(v));
                    assertThat(longs.lastIndexOf(v)).isEqualTo(ref.lastIndexOf(v));
                }
                default -> {
                    int mod = random.nextInt(2, 9);
                    boolean removed = ref.removeIf(e -> e % mod == 0);
                    assertThat(ints.removeIf(e -> e % mod == 0)).isEqualTo(removed);
                    assertThat(longs.removeIf(e -> e % mod == 0)).isEqualTo(removed);
                }
            }
            if (ref.size() > 200) {
                ints.clear();
                longs.clear();
                ref.clear();
            }
            assertThat(ints.size()).isEqualTo(ref.size());
            assertThat(longs.size()).isEqualTo(ref.size());
        }
        assertThat(ints.asList()).isEqualTo(ref);
        assertThat(ints.hashCode()).isEqualTo(ref.hashCode());
        assertThat(ints).isEqualTo(new IntArrayList(ints));
        assertThat(longs).isEqualTo(new LongArrayList(longs));
        assertThat(longs.longStream().mapToInt(l -> (int) l).boxed().toList()).isEqualTo(ref);
    }

    @Test
    void writesAreAtomic() throws InterruptedException {
        int perThread = 10_000;
        StampedIntList ints = new StampedIntList();
        StampedLongList longs = new StampedLongList();
        ObjList<Integer> objs = ObjList.concurrent();
        ints.add(0);
        longs.add(0);
        concurrently(id -> {
            for (int i = 0; i < perThread; i++) {
                ints.incrementAndGet(0);
                longs.getAndAccumulate(0, 2, Long::sum);
                objs.add(id);
                assertThat(objs.get(objs.size() - 1)).isNotNull();
            }
        });
        assertThat(ints.firstInt()).isEqualTo(THREADS * perThread);
        assertThat(longs.lastLong()).isEqualTo(2L * THREADS * perThread);
        assertThat(objs.size()).isEqualTo(THREADS * perThread);
        int[] counts = new int[THREADS];
        objs.forEach(id -> counts[id]++);
        assertThat(counts).containsOnly(perThread);
    }

    @Test
    void readersSeeWholeLists() throws InterruptedException {
        ObjList<Integer> list = ObjList.concurrent();
        concurrently(id -> {
            for (int i = 0; i < 20_000; i++) {
                if (id == 0) {
                    list.add(i);
                    if (list.size() > 64) {
                        list.removeFirst();
                    }
                } else {
                    Object[] snapshot = list.toArray();
                    for (int j = 1; j < snapshot.length; j++) {
                        assertThat((int) snapshot[j]).isEqualTo((int) snapshot[j - 1] + 1);
                    }
                }
            }
        });
    }

    @Test
    void snapshotsAllowWrites() {
        IntList ints = IntList.concurrent();
        ObjList<String> objs = ObjList.concurrent();
        ObjSequence<String> weak = ObjSequence.concurrentWeak();
        ints.addAll(1, 2, 3);
        objs.add("a");
        weak.add("a");
        ints.forEach(ints::add);
        objs.forEach(objs::add);
        weak.forEach(weak::add);
        assertThat(ints.toIntArray()).containsExactly(1, 2, 3, 1, 2, 3);
        assertThat(objs.asList()).containsExactly("a", "a");
        assertThat(weak.toArray()).containsExactly("a", "a");
        var it = objs.iterator();
        it.next();
        assertThatThrownBy(it::remove).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ints.iterator().remove()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void traversalSnapshotsSurviveWritesAndStayPrivate() {
        IntList ints = IntList.concurrent();
        LongList longs = LongList.concurrent();
        ObjList<String> objs = ObjList.concurrent();
        ints.add(1);
        longs.add(2);
        objs.add("a");

        var oldInts = ints.intStream();
        var oldLongs = longs.iterator();
        var oldObjs = objs.iterator();
        ints.toIntArray()[0] = 10;
        longs.toLongArray()[0] = 20;
        objs.toArray()[0] = "z";

        ints.set(0, 3);
        longs.addAndGet(0, 2);
        objs.clear();
        objs.add("b");

        assertThat(oldInts.toArray()).containsExactly(1);
        assertThat(oldLongs.nextLong()).isEqualTo(2);
        assertThat(oldObjs.next()).isEqualTo("a");
        assertThat(ints.iterator().nextInt()).isEqualTo(3);
        assertThat(longs.longStream().toArray()).containsExactly(4);
        assertThat(objs.stream().toList()).containsExactly("b");
    }

    @Test
    void bulkOperationsMatchUnlockedLists() {
        IntList ints = IntList.concurrent();
        LongList longs = LongList.concurrent();
        ObjList<String> objs = ObjList.concurrent();
        ints.addAll(1, 2, 3, 2);
        longs.addAll(1, 2, 3, 2);
        objs.addAll(ObjList.of("a", "b", "c", "b"));
        assertThat(ints.containsAll(3, 1)).isTrue();
        assertThat(ints.containsAll(IntList.of(3, 4))).isFalse();
        assertThat(longs.containsAll(LongList.of(3, 1))).isTrue();
        assertThat(longs.containsAll(4)).isFalse();
        assertThat(objs.containsAll(ObjList.of("c", "a"))).isTrue();
        assertThat(objs.containsAll(ObjList.of("c", "d"))).isFalse();

        assertThat(ints.removeAll(2, 9)).isTrue();
        assertThat(longs.removeAll(LongList.of(2, 9))).isTrue();
        assertThat(objs.removeAll(ObjList.of("b", "z"))).isTrue();
        assertThat(ints).isEqualTo(IntList.of(1, 3));
        assertThat(longs).isEqualTo(LongList.of(1, 3));
        assertThat(objs).isEqualTo(ObjList.of("a", "c"));
        assertThat(ints.retainAll(IntList.of(3))).isTrue();
        assertThat(longs.retainAll(3)).isTrue();
        assertThat(objs.retainAll(ObjList.of("c"))).isTrue();
        assertThat(ints.toIntArray()).containsExactly(3);
        assertThat(longs.toLongArray()).containsExactly(3);
        assertThat(objs.toArray()).containsExactly("c");
    }

    @Test
    void weakBulkOperationsCompareAsTheArgumentDoes() {
        String a = new String("a");
        String b = new String("b");
        ObjSequence<String> equal = ObjSequence.concurrentWeak();
        ObjSequence<String> identical = ObjSequence.concurrentWeakIdentity();
        for (ObjSequence<String> list : List.of(equal, identical)) {
            list.add(a);
            list.add(b);
        }
        ObjSequence<String> copies = ObjSequence.concurrentWeakIdentity();
        String copy = new String("a");
        copies.add(copy);
        assertThat(equal.containsAll(copies)).isTrue();
        assertThat(identical.containsAll(copies)).isFalse();
        assertThat(equal.removeAll(copies)).isFalse();
        assertThat(identical.removeAll(copies)).isFalse();
        assertThat(identical.removeAll(ObjList.of(copy))).isTrue();
        assertThat(equal.retainAll(identical)).isTrue();
        assertThat(equal.toArray()).containsExactly(b);
        assertThat(copies.first()).isSameAs(copy);
    }

    @Test
    @Timeout(30)
    void listsTakeThemselvesAndEachOtherAsArguments() throws InterruptedException {
        IntList ints = IntList.concurrent();
        ints.addAll(1, 2, 3);
        assertThat(ints.containsAll(ints.reversed())).isTrue();
        assertThat(ints.retainAll(ints)).isFalse();
        assertThat(ints.removeAll(ints.reversed())).isTrue();
        assertThat(ints.isEmpty()).isTrue();
        ObjSequence<String> weak = ObjSequence.concurrentWeak();
        weak.add("a");
        assertThat(weak.retainAll(weak)).isFalse();
        assertThat(weak.removeAll(weak)).isTrue();

        ObjList<Integer> first = ObjList.concurrent();
        ObjList<Integer> second = ObjList.concurrent();
        concurrently(id -> {
            for (int i = 0; i < 2_000; i++) {
                ObjList<Integer> mine = id % 2 == 0 ? first : second;
                mine.add(i & 15);
                mine.removeAll(mine == first ? second : first);
            }
        });
    }

    @Test
    void containsAllSeesOneState() throws InterruptedException {
        StampedIntList ints = new StampedIntList();
        StampedLongList longs = new StampedLongList();
        ObjList<Integer> objs = ObjList.concurrent();
        ints.add(1);
        longs.add(1);
        objs.add(1);
        ObjList<Integer> both = ObjList.of(1, 2);
        concurrently(id -> {
            for (int i = 0; i < 20_000; i++) {
                if (id == 0) {
                    ints.set(0, 1 + (i & 1));
                    longs.set(0, 1 + (i & 1));
                    objs.set(0, 1 + (i & 1));
                } else {
                    assertThat(ints.containsAll(1, 2)).isFalse();
                    assertThat(longs.containsAll(1, 2)).isFalse();
                    assertThat(objs.containsAll(both)).isFalse();
                }
            }
        });
    }

    @Test
    void equalsSeesOneState() throws InterruptedException {
        IntList ints = IntList.concurrent();
        ObjList<Integer> objs = ObjList.concurrent();
        ints.add(1);
        objs.add(1);
        IntList otherInts = IntList.of(1, 3);
        ObjList<Integer> otherObjs = ObjList.of(1, 3);
        concurrently(id -> {
            for (int i = 0; i < 20_000; i++) {
                if (id == 0) {
                    ints.add(2);
                    ints.removeAt(1);
                    objs.add(2);
                    objs.removeAt(1);
                } else {
                    assertThat(ints.equals(otherInts)).isFalse();
                    assertThat(otherInts.equals(ints)).isFalse();
                    assertThat(new IntArrayList(otherInts).equals(ints)).isFalse();
                    assertThat(objs.equals(otherObjs)).isFalse();
                    assertThat(otherObjs.equals(objs)).isFalse();
                }
            }
        });
    }

}
