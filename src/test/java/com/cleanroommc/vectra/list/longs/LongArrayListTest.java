/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.set.longs.LongSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LongArrayListTest {

    @ParameterizedTest
    @ValueSource(longs = { 1, 2, 3, 4 })
    void matchesArrayList(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        LongArrayList list = new LongArrayList();
        List<Long> ref = new ArrayList<>();
        for (int op = 0; op < 50_000; op++) {
            if (op % 1000 == 999) {
                list.trimToSize();
            }
            long v = Keys.nextLong(random, 64);
            switch (random.nextInt(9)) {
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
                case 4 -> assertThat(list.removeValue(v)).isEqualTo(ref.remove((Long) v));
                case 5 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        assertThat(list.set(i, v)).isEqualTo(ref.set(i, v));
                    }
                }
                case 6 -> {
                    assertThat(list.indexOf(v)).isEqualTo(ref.indexOf(v));
                    assertThat(list.lastIndexOf(v)).isEqualTo(ref.lastIndexOf(v));
                    assertThat(list.contains(v)).isEqualTo(ref.contains(v));
                }
                case 7 -> {
                    int mod = random.nextInt(2, 9);
                    assertThat(list.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                }
                default -> {
                    LongIterator it = list.iterator();
                    var refIt = ref.iterator();
                    while (it.hasNext()) {
                        long e = it.nextLong();
                        assertThat(e).isEqualTo(refIt.next());
                        if ((e & 3) == 0) {
                            it.remove();
                            refIt.remove();
                        }
                    }
                    assertThat(refIt.hasNext()).isFalse();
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
        assertThat(list.toLongArray()).containsExactly(ref.stream().mapToLong(Long::longValue).toArray());
    }

    @org.junit.jupiter.api.Test
    void contracts() {
        LongArrayList list = new LongArrayList();
        assertThatThrownBy(list::firstLong).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> list.get(0)).isInstanceOf(IndexOutOfBoundsException.class);
        list.add(3);
        list.add(7);
        assertThat(list.firstLong()).isEqualTo(3);
        assertThat(list.lastLong()).isEqualTo(7);
        LongArrayList other = new LongArrayList(4);
        other.add(3);
        other.add(7);
        assertThat(list).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(list.asList().contains("3")).isFalse();
        assertThat(list.asList().contains(null)).isFalse();
        assertThat(list.asList().indexOf(7)).isEqualTo(-1);
        assertThat(list.forEachWhile(v -> v < 5)).isFalse();
        assertThat(list).hasToString("[3, 7]");
    }

    @Test
    void bulk() {
        LongArrayList list = new LongArrayList(LongList.of(1, 2, 3));
        assertThat(list.addAll(list)).isTrue();
        assertThat(list).hasToString("[1, 2, 3, 1, 2, 3]");
        assertThat(list.addAll()).isFalse();
        assertThat(list.containsAll(3, 1)).isTrue();
        assertThat(list.removeAll(2)).isTrue();
        assertThat(list.retainAll(LongSet.of(1))).isTrue();
        assertThat(list).isEqualTo(LongList.of(1, 1)).isEqualTo(new LongArrayList(list));
    }

    @Test
    void numeric() {
        LongArrayList list = new LongArrayList(LongList.of(5, 10));
        assertThat(list.getAndIncrement(0)).isEqualTo(5);
        assertThat(list.incrementAndGet(0)).isEqualTo(7);
        assertThat(list.addAndGet(1, -3)).isEqualTo(7);
        assertThat(list.getAndUpdate(1, v -> v * 2)).isEqualTo(7);
        assertThat(list.accumulateAndGet(1, 4, Math::max)).isEqualTo(14);
        assertThat(list).isEqualTo(LongList.of(7, 14));
        assertThatThrownBy(() -> list.incrementAndGet(2)).isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    void unmodifiable() {
        LongList list = LongList.of(1, 2, 3);
        assertThat(list)
                .isEqualTo(new LongArrayList(list))
                .hasSameHashCodeAs(new LongArrayList(list))
                .hasToString("[1, 2, 3]");
        assertThat(LongList.copyOf(list)).isSameAs(list);
        assertThat(LongList.of()).isSameAs(LongList.copyOf(new LongArrayList()));
        assertThat(list.asList()).containsExactly(1L, 2L, 3L);
        assertThatThrownBy(() -> list.add(4)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> list.incrementAndGet(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> list.asList().set(0, 1L)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> list.iterator().remove()).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1, 2 })
    void reversedMatchesArrayList(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        LongArrayList backing = new LongArrayList();
        LongList list = backing.reversed();
        List<Long> ref = new ArrayList<Long>().reversed();
        for (int op = 0; op < 20_000; op++) {
            long v = Keys.nextLong(random, 64);
            switch (random.nextInt(8)) {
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
                case 4 -> assertThat(list.removeValue(v)).isEqualTo(ref.remove(Long.valueOf(v)));
                case 5 -> {
                    if (!ref.isEmpty()) {
                        int i = random.nextInt(ref.size());
                        assertThat(list.set(i, v)).isEqualTo(ref.set(i, v));
                    }
                }
                case 6 -> {
                    assertThat(list.indexOf(v)).isEqualTo(ref.indexOf(v));
                    assertThat(list.lastIndexOf(v)).isEqualTo(ref.lastIndexOf(v));
                }
                default -> assertThat(list.asList()).isEqualTo(ref);
            }
        }
        assertThat(list.toLongArray()).containsExactly(ref.stream().mapToLong(Long::longValue).toArray());
        assertThat(list.longStream().toArray()).containsExactly(list.toLongArray());
        assertThat(list.hashCode()).isEqualTo(ref.hashCode());
        assertThat(list.reversed()).isSameAs(backing);
        if (!ref.isEmpty()) {
            assertThat(list.firstLong()).isEqualTo(ref.getFirst());
            assertThat(list.lastLong()).isEqualTo(ref.getLast());
        }
        LongIterator it = list.iterator();
        for (Long expected : ref) {
            assertThat(it.nextLong()).isEqualTo(expected);
        }
        assertThat(it.hasNext()).isFalse();
    }

    @Test
    void reversedImmutableRejectsWrites() {
        LongList list = LongList.of(1, 2, 3).reversed();
        assertThat(list).isEqualTo(LongList.of(3, 2, 1));
        assertThat(list.toString()).isEqualTo("[3, 2, 1]");
        assertThatThrownBy(() -> list.add(4)).isInstanceOf(UnsupportedOperationException.class);
    }

}
