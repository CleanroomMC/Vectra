/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.bimap.ints.Int2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2IntBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ObjBiMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.bimap.floats.Float2IntHashBiMap;
import com.cleanroommc.vectra.bimap.ints.Int2IntHashBiMap;
import com.cleanroommc.vectra.bimap.ints.Int2ObjHashBiMap;
import com.cleanroommc.vectra.bimap.longs.Long2LongHashBiMap;
import com.cleanroommc.vectra.bimap.objs.Obj2ObjHashBiMap;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BiMapsTest {

    @Test
    void int2ObjMatchesReference() {
        SplittableRandom random = new SplittableRandom(1);
        Int2ObjHashBiMap<String> map = new Int2ObjHashBiMap<>();
        Ref<Integer, String> ref = new Ref<>();
        for (int op = 0; op < 60_000; op++) {
            int k = random.nextInt(300);
            String v = Integer.toString(random.nextInt(300));
            switch (random.nextInt(8)) {
                case 0, 1 -> {
                    if (ref.canBind(k, v)) {
                        assertThat(map.put(k, v)).isEqualTo(ref.bind(k, v, false));
                    } else {
                        assertThatThrownBy(() -> map.put(k, v)).isInstanceOf(IllegalArgumentException.class);
                    }
                }
                case 2 -> assertThat(map.forcePut(k, v)).isEqualTo(ref.bind(k, v, true));
                case 3 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 4 -> {
                    Obj2IntBiMap<String> inverse = map.inverse();
                    Integer owner = ref.backward.get(v);
                    assertThat(inverse.getOrDefault(v, -1)).isEqualTo(owner == null ? -1 : owner);
                    assertThat(map.containsValue(v)).isEqualTo(owner != null);
                    if (random.nextBoolean()) {
                        Integer old = ref.backward.get(v);
                        if (ref.forward.containsKey(k) && !v.equals(ref.forward.get(k))) {
                            assertThatThrownBy(() -> inverse.put(v, k)).isInstanceOf(IllegalArgumentException.class);
                        } else {
                            assertThat(inverse.put(v, k)).isEqualTo(old == null ? 0 : old);
                            ref.bind(k, v, true);
                        }
                    } else {
                        assertThat(inverse.remove(v)).isEqualTo(owner == null ? 0 : owner);
                        if (owner != null) {
                            ref.remove(owner);
                        }
                    }
                }
                case 5 -> {
                    String merged = ref.forward.containsKey(k) ? ref.forward.get(k) + "x" : v;
                    if (ref.canBind(k, merged)) {
                        assertThat(map.merge(k, v, (a, b) -> a + "x")).isEqualTo(merged);
                        ref.bind(k, merged, false);
                    } else {
                        assertThatThrownBy(() -> map.merge(k, v, (a, b) -> a
                                        + "x")).isInstanceOf(IllegalArgumentException.class);
                    }
                }
                case 6 -> {
                    if (random.nextInt(100) == 0) {
                        assertThat(map.removeIf((a, b) -> a % 3 == 0)).isEqualTo(ref.forward
                                        .keySet()
                                        .stream()
                                        .anyMatch(a -> a % 3 == 0));
                        ref.forward.keySet().stream().filter(a -> a % 3 == 0).toList().forEach(ref::remove);
                    }
                }
                default -> {
                    if (random.nextInt(2000) == 0) {
                        map.clear();
                        ref.forward.clear();
                        ref.backward.clear();
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.forward.size());
            assertThat(map.inverse().size()).isEqualTo(ref.backward.size());
        }
        assertThat(map.asMap()).isEqualTo(ref.forward);
        assertThat(map.inverse().asMap()).isEqualTo(ref.backward);
        assertThat(map.inverse().inverse()).isSameAs(map);
    }

    @Test
    void float2IntMatchesReference() {
        SplittableRandom random = new SplittableRandom(2);
        float[] keys = { 0F, -0F, Float.NaN, 1.5F, -2F, 3F, 4F, 5F, 6F, 7F };
        Float2IntHashBiMap map = new Float2IntHashBiMap();
        Int2FloatBiMap inverse = map.inverse();
        Ref<Float, Integer> ref = new Ref<>();
        for (int op = 0; op < 60_000; op++) {
            float k = keys[random.nextInt(keys.length)];
            int v = random.nextInt(12);
            switch (random.nextInt(6)) {
                case 0, 1 -> {
                    if (ref.canBind(k, v)) {
                        Integer old = ref.bind(k, v, false);
                        assertThat(map.put(k, v)).isEqualTo(old == null ? 0 : old);
                    } else {
                        assertThatThrownBy(() -> map.put(k, v)).isInstanceOf(IllegalArgumentException.class);
                    }
                }
                case 2 -> {
                    Integer old = ref.bind(k, v, true);
                    assertThat(map.forcePut(k, v)).isEqualTo(old == null ? 0 : old);
                }
                case 3, 4 -> {
                    boolean force = random.nextBoolean();
                    Integer held = ref.forward.get(k);
                    if (!force && held != null && held != v) {
                        assertThatThrownBy(() -> inverse.put(v, k)).isInstanceOf(IllegalArgumentException.class);
                    } else {
                        Float owner = ref.backward.get(v);
                        if (held != null && held != v) {
                            ref.remove(k);
                        }
                        ref.bind(k, v, true);
                        float old = force ? inverse.forcePut(v, k) : inverse.put(v, k);
                        assertThat(Float.valueOf(old)).isEqualTo(owner == null ? Float.valueOf(0F) : owner);
                    }
                }
                default -> {
                    Integer old = ref.remove(k);
                    assertThat(map.remove(k)).isEqualTo(old == null ? 0 : old);
                }
            }
            assertThat(map.size()).isEqualTo(ref.forward.size());
            assertThat(inverse.size()).isEqualTo(ref.backward.size());
        }
        assertThat(map.asMap()).isEqualTo(ref.forward);
        assertThat(inverse.asMap()).isEqualTo(ref.backward);
    }

    @Test
    void int2IntCountersAndCursor() {
        Int2IntHashBiMap map = new Int2IntHashBiMap();
        map.put(1, 10);
        map.put(2, 20);
        assertThatThrownBy(() -> map.addAndGet(1, 10)).isInstanceOf(IllegalArgumentException.class);
        assertThat(map.get(1)).isEqualTo(10);
        assertThat(map.addAndGet(1, 5)).isEqualTo(15);
        assertThat(map.inverse().get(15)).isEqualTo(1);
        assertThat(map.inverse().containsKey(10)).isFalse();
        assertThat(map.incrementAndGet(3)).isEqualTo(1);
        Int2IntBiMap inverse = map.inverse();
        assertThat(inverse.get(1)).isEqualTo(3);
        for (Int2IntCursor cursor = map.cursor(); cursor.hasNext();) {
            cursor.next();
            if (cursor.key() == 2) {
                cursor.value(21);
            } else if (cursor.key() == 3) {
                cursor.remove();
            }
        }
        assertThat(inverse.asMap()).isEqualTo(Map.of(15, 1, 21, 2));
        Int2IntCursor cursor = map.cursor();
        cursor.next();
        int other = cursor.key() == 1 ? 21 : 15;
        assertThatThrownBy(() -> cursor.value(other)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Int2IntHashBiMap(com.cleanroommc.vectra.api.map.ints.Int2IntMap.of(1, 5, 2,
                5))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void objAndLongPairs() {
        Obj2ObjHashBiMap<String, Integer> map = new Obj2ObjHashBiMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Obj2ObjBiMap<Integer, String> inverse = map.inverse();
        assertThat(inverse.get(2)).isEqualTo("b");
        assertThat(inverse.forcePut(2, "a")).isEqualTo("b");
        assertThat(map.asMap()).isEqualTo(Map.of("a", 2));
        assertThat(map.compute("a", (k, v) -> null)).isNull();
        assertThat(inverse.isEmpty()).isTrue();
        assertThatThrownBy(() -> map.put("a", null)).isInstanceOf(NullPointerException.class);

        Long2LongHashBiMap longs = new Long2LongHashBiMap();
        for (long i = 0; i < 1000; i++) {
            longs.put(i << 32, -i);
        }
        assertThat(longs.inverse().get(-999)).isEqualTo(999L << 32);
        assertThat(longs.inverse().remove(0)).isZero();
        assertThat(longs.containsKey(0)).isFalse();
        assertThat(longs).isEqualTo(new Long2LongHashBiMap(longs));
    }

    /**
     * Reference bimap over two JDK maps. Returns {@code false} from a write that would bind a value twice.
     */
    private static final class Ref<K, V> {

        final Map<K, V> forward = new HashMap<>();
        final Map<V, K> backward = new HashMap<>();

        boolean canBind(K key, V value) {
            K owner = backward.get(value);
            return owner == null || owner.equals(key);
        }

        V bind(K key, V value, boolean force) {
            K owner = backward.get(value);
            if (owner != null && !owner.equals(key)) {
                if (!force) {
                    throw new IllegalArgumentException();
                }
                forward.remove(owner);
            }
            V old = forward.put(key, value);
            if (old != null) {
                backward.remove(old);
            }
            backward.put(value, key);
            return old;
        }

        V remove(K key) {
            V old = forward.remove(key);
            if (old != null) {
                backward.remove(old);
            }
            return old;
        }

    }

}
