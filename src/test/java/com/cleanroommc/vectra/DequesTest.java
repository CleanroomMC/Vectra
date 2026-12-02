/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.queue.booleans.BooleanArrayDeque;
import com.cleanroommc.vectra.queue.ints.IntArrayDeque;
import com.cleanroommc.vectra.queue.longs.LongArrayDeque;
import com.cleanroommc.vectra.queue.objs.ObjArrayDeque;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DequesTest {

    private static Boolean[] toBoxed(boolean[] values) {
        Boolean[] boxed = new Boolean[values.length];
        for (int i = 0; i < values.length; i++) {
            boxed[i] = values[i];
        }
        return boxed;
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3 })
    void intMatchesArrayDeque(int seed) {
        SplittableRandom random = new SplittableRandom(seed);
        IntArrayDeque deque = new IntArrayDeque();
        ArrayDeque<Integer> ref = new ArrayDeque<>();
        for (int op = 0; op < 50_000; op++) {
            int v = random.nextInt(64);
            switch (random.nextInt(12)) {
                case 0, 1 -> {
                    deque.addFirst(v);
                    ref.addFirst(v);
                }
                case 2, 3 -> {
                    deque.addLast(v);
                    ref.addLast(v);
                }
                case 4 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeFirstInt()).isEqualTo(ref.removeFirst());
                    }
                }
                case 5 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeLastInt()).isEqualTo(ref.removeLast());
                    }
                }
                case 6 -> assertThat(deque.removeValue(v)).isEqualTo(ref.removeFirstOccurrence(v));
                case 7 -> assertThat(deque.contains(v)).isEqualTo(ref.contains(v));
                case 8 -> {
                    if (random.nextInt(20) == 0) {
                        int mod = random.nextInt(2, 5);
                        assertThat(deque.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                    }
                }
                case 9 -> {
                    if (random.nextInt(20) == 0) {
                        IntIterator it = deque.iterator();
                        Iterator<Integer> refIt = ref.iterator();
                        while (it.hasNext()) {
                            int e = it.nextInt();
                            assertThat(e).isEqualTo(refIt.next());
                            if (e % 3 == 0) {
                                it.remove();
                                refIt.remove();
                            }
                        }
                        assertThat(refIt.hasNext()).isFalse();
                    }
                }
                case 10 -> {
                    if (random.nextInt(100) == 0) {
                        deque.trimToSize();
                    }
                }
                default -> {
                    if (random.nextInt(500) == 0) {
                        deque.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(deque.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(deque.firstInt()).isEqualTo(ref.getFirst());
                assertThat(deque.lastInt()).isEqualTo(ref.getLast());
            }
        }
        assertThat(deque.intStream().boxed().toList()).isEqualTo(List.copyOf(ref));
        assertThat(deque.toIntArray()).containsExactly(ref.stream().mapToInt(Integer::intValue).toArray());
        assertThat(deque.toString()).isEqualTo(ref.toString());
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3 })
    void booleanMatchesArrayDeque(int seed) {
        SplittableRandom random = new SplittableRandom(seed);
        BooleanArrayDeque deque = new BooleanArrayDeque();
        ArrayDeque<Boolean> ref = new ArrayDeque<>();
        for (int op = 0; op < 50_000; op++) {
            boolean v = random.nextBoolean();
            switch (random.nextInt(12)) {
                case 0, 1, 2 -> {
                    deque.addFirst(v);
                    ref.addFirst(v);
                }
                case 3, 4, 5 -> {
                    deque.addLast(v);
                    ref.addLast(v);
                }
                case 6 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeFirstBoolean()).isEqualTo(ref.removeFirst());
                    }
                }
                case 7 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeLastBoolean()).isEqualTo(ref.removeLast());
                    }
                }
                case 8 -> assertThat(deque.removeValue(v)).isEqualTo(ref.removeFirstOccurrence(v));
                case 9 -> {
                    if (random.nextInt(50) == 0) {
                        BooleanIterator it = deque.iterator();
                        Iterator<Boolean> refIt = ref.iterator();
                        while (it.hasNext()) {
                            boolean e = it.nextBoolean();
                            assertThat(e).isEqualTo(refIt.next());
                            if (e && random.nextInt(4) == 0) {
                                it.remove();
                                refIt.remove();
                            }
                        }
                        assertThat(refIt.hasNext()).isFalse();
                    }
                }
                case 10 -> {
                    if (random.nextInt(100) == 0) {
                        deque.trimToSize();
                    }
                }
                default -> {
                    if (random.nextInt(2000) == 0) {
                        deque.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(deque.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(deque.firstBoolean()).isEqualTo(ref.getFirst());
                assertThat(deque.lastBoolean()).isEqualTo(ref.getLast());
            }
        }
        assertThat(ref.size()).isGreaterThan(64);
        assertThat(deque.intStream().mapToObj(i -> i != 0).toList()).isEqualTo(List.copyOf(ref));
        assertThat(deque.toString()).isEqualTo(ref.toString());
        assertThat(deque.removeIf(e -> e)).isEqualTo(ref.removeIf(e -> e));
        assertThat(new ArrayList<>(List.of(toBoxed(deque.toBooleanArray())))).isEqualTo(List.copyOf(ref));
    }

    @Test
    void longWrapsAndStreams() {
        LongArrayDeque deque = new LongArrayDeque(4);
        ArrayDeque<Long> ref = new ArrayDeque<>();
        SplittableRandom random = new SplittableRandom(4);
        for (int op = 0; op < 20_000; op++) {
            long v = Keys.nextLong(random, 1000);
            if (random.nextBoolean()) {
                deque.addFirst(v);
                ref.addFirst(v);
            } else {
                deque.addLast(v);
                ref.addLast(v);
            }
            if (random.nextInt(3) == 0) {
                assertThat(deque.removeLastLong()).isEqualTo(ref.removeLast());
            }
            if (random.nextInt(3) == 0) {
                assertThat(deque.removeFirstLong()).isEqualTo(ref.removeFirst());
            }
        }
        List<Long> seen = new ArrayList<>();
        for (LongIterator it = deque.iterator(); it.hasNext();) {
            seen.add(it.nextLong());
        }
        assertThat(seen).isEqualTo(List.copyOf(ref));
        assertThat(deque.longStream().boxed().toList()).isEqualTo(seen);
        assertThat(new LongArrayDeque(deque).toLongArray()).isEqualTo(deque.toLongArray());
    }

    @Test
    void objMatchesArrayDeque() {
        SplittableRandom random = new SplittableRandom(5);
        ObjArrayDeque<String> deque = new ObjArrayDeque<>();
        ArrayDeque<String> ref = new ArrayDeque<>();
        for (int op = 0; op < 30_000; op++) {
            String v = Integer.toString(random.nextInt(40));
            switch (random.nextInt(7)) {
                case 0 -> {
                    deque.addFirst(v);
                    ref.addFirst(v);
                }
                case 1, 2 -> {
                    deque.add(v);
                    ref.add(v);
                }
                case 3 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeFirst()).isEqualTo(ref.removeFirst());
                    }
                }
                case 4 -> {
                    if (!ref.isEmpty()) {
                        assertThat(deque.removeLast()).isEqualTo(ref.removeLast());
                    }
                }
                case 5 -> assertThat(deque.remove(v)).isEqualTo(ref.removeFirstOccurrence(v));
                default -> {
                    if (random.nextInt(50) == 0) {
                        assertThat(deque.removeIf(e -> e.length() == 1)).isEqualTo(ref.removeIf(e -> e.length() == 1));
                    }
                }
            }
            assertThat(deque.size()).isEqualTo(ref.size());
        }
        assertThat(deque.stream().toList()).isEqualTo(List.copyOf(ref));
        assertThat(deque.toArray()).isEqualTo(ref.toArray());
    }

    @Test
    void contracts() {
        IntArrayDeque deque = new IntArrayDeque(0);
        assertThatThrownBy(deque::firstInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(deque::removeLastInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> new IntArrayDeque(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ObjArrayDeque<>().add(null)).isInstanceOf(NullPointerException.class);
        deque.addAll(1, 2, 3);
        IntIterator it = deque.iterator();
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
        assertThat(deque.toString()).isEqualTo("[1, 2, 3]");
    }

}
