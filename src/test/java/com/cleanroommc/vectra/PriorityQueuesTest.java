/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.queue.ints.IntHeapPriorityQueue;
import com.cleanroommc.vectra.queue.longs.LongHeapPriorityQueue;
import com.cleanroommc.vectra.queue.objs.ObjHeapPriorityQueue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriorityQueuesTest {

    private static List<Integer> sorted(Iterable<Integer> values) {
        List<Integer> list = new ArrayList<>();
        values.forEach(list::add);
        list.sort(null);
        return list;
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void intMatchesPriorityQueue(boolean reversed) {
        SplittableRandom random = new SplittableRandom(reversed ? 1 : 2);
        IntHeapPriorityQueue queue = reversed
                ? new IntHeapPriorityQueue((a, b) -> Integer.compare(b, a))
                : new IntHeapPriorityQueue();
        PriorityQueue<Integer> ref = new PriorityQueue<>(reversed ? Comparator.reverseOrder() : null);
        for (int op = 0; op < 50_000; op++) {
            int v = Keys.nextInt(random, 200);
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> {
                    queue.add(v);
                    ref.add(v);
                }
                case 3, 4 -> {
                    if (!ref.isEmpty()) {
                        assertThat(queue.removeFirstInt()).isEqualTo(ref.poll());
                    }
                }
                case 5 -> assertThat(queue.removeValue(v)).isEqualTo(ref.remove(v));
                case 6 -> {
                    if (random.nextInt(30) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(queue.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                    }
                }
                default -> {
                    if (random.nextInt(30) == 0) {
                        List<Integer> seen = new ArrayList<>();
                        List<Integer> kept = new ArrayList<>();
                        for (IntIterator it = queue.iterator(); it.hasNext();) {
                            int e = it.nextInt();
                            seen.add(e);
                            if (random.nextBoolean()) {
                                it.remove();
                                ref.remove(e);
                            } else {
                                kept.add(e);
                            }
                        }
                        assertThat(seen).hasSize(seen.size());
                        assertThat(sorted(kept)).isEqualTo(sorted(ref));
                    }
                }
            }
            assertThat(queue.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(queue.firstInt()).isEqualTo(ref.peek());
            }
        }
        List<Integer> drained = new ArrayList<>();
        while (!queue.isEmpty()) {
            drained.add(queue.removeFirstInt());
        }
        List<Integer> expected = new ArrayList<>();
        while (!ref.isEmpty()) {
            expected.add(ref.poll());
        }
        assertThat(drained).isEqualTo(expected);
    }

    @Test
    void iteratorRemovalVisitsEveryElementOnce() {
        SplittableRandom random = new SplittableRandom(3);
        for (int round = 0; round < 2000; round++) {
            IntHeapPriorityQueue queue = new IntHeapPriorityQueue();
            List<Integer> all = new ArrayList<>();
            for (int i = random.nextInt(1, 40); i > 0; i--) {
                int v = random.nextInt(1000);
                queue.add(v);
                all.add(v);
            }
            List<Integer> seen = new ArrayList<>();
            List<Integer> kept = new ArrayList<>();
            for (IntIterator it = queue.iterator(); it.hasNext();) {
                int e = it.nextInt();
                seen.add(e);
                if (random.nextBoolean()) {
                    it.remove();
                } else {
                    kept.add(e);
                }
            }
            assertThat(sorted(seen)).isEqualTo(sorted(all));
            assertThat(sorted(queue.intStream().boxed().toList())).isEqualTo(sorted(kept));
            int last = Integer.MIN_VALUE;
            while (!queue.isEmpty()) {
                int e = queue.removeFirstInt();
                assertThat(e).isGreaterThanOrEqualTo(last);
                last = e;
            }
        }
    }

    @Test
    void longAndObjDrainInOrder() {
        SplittableRandom random = new SplittableRandom(4);
        LongHeapPriorityQueue longs = new LongHeapPriorityQueue();
        ObjHeapPriorityQueue<String> strings = new ObjHeapPriorityQueue<>();
        ObjHeapPriorityQueue<String> byLength = new ObjHeapPriorityQueue<>(0,
                Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
        PriorityQueue<Long> longRef = new PriorityQueue<>();
        PriorityQueue<String> stringRef = new PriorityQueue<>();
        for (int i = 0; i < 10_000; i++) {
            long v = Keys.nextLong(random, 1L << 40);
            longs.add(v);
            longRef.add(v);
            String s = Long.toString(v, 36);
            strings.add(s);
            byLength.add(s);
            stringRef.add(s);
            if (random.nextInt(3) == 0) {
                assertThat(longs.removeFirstLong()).isEqualTo(longRef.poll());
                assertThat(strings.removeFirst()).isEqualTo(stringRef.poll());
            }
        }
        while (!longRef.isEmpty()) {
            assertThat(longs.removeFirstLong()).isEqualTo(longRef.poll());
            assertThat(strings.removeFirst()).isEqualTo(stringRef.poll());
        }
        String prev = "";
        while (!byLength.isEmpty()) {
            String s = byLength.removeFirst();
            assertThat(s.length()).isGreaterThanOrEqualTo(prev.length());
            prev = s;
        }
        Iterator<String> it = strings.iterator();
        assertThat(it.hasNext()).isFalse();
    }

    @Test
    void contracts() {
        IntHeapPriorityQueue queue = new IntHeapPriorityQueue(IntList.of(5, 3, 9, 1));
        assertThat(queue.firstInt()).isEqualTo(1);
        assertThat(queue.comparator()).isNull();
        assertThat(queue.removeFirstInt()).isEqualTo(1);
        queue.clear();
        assertThatThrownBy(queue::firstInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(queue::removeFirstInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> new ObjHeapPriorityQueue<String>().add(null)).isInstanceOf(NullPointerException.class);
    }

}
