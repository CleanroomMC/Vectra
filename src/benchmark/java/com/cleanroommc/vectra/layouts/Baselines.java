/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.util.HashMap;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

final class Baselines {

    private Baselines() { }

    static IntIntTable intTable(String layout) {
        return switch (layout) {
            case "vectra" -> {
                var m = new Int2IntHashMap();
                yield new Ints(m::get, m::put, m::remove);
            }
            case "swiss" -> new SwissInt2Int();
            case "linear" -> new LinearInt2Int();
            case "interleave" -> new InterleaveInt2Int();
            case "fastutil" -> {
                var m = new Int2IntOpenHashMap();
                yield new Ints(m::get, m::put, m::remove);
            }
            case "jdk" -> {
                var m = new HashMap<Integer, Integer>();
                yield new Ints(k -> m.getOrDefault(k, 0), (k, v) -> orZero(m.put(k, v)), k -> orZero(m.remove(k)));
            }
            default -> throw new IllegalArgumentException(layout);
        };
    }

    static <K> ObjIntTable<K> customTable(HashStrategy<? super K> strategy) {
        var m = new Obj2IntCustomHashMap<K>(strategy);
        return new Objs<>(m::get, m::put, m::remove);
    }

    static <K> ObjIntTable<K> objTable(String layout) {
        return switch (layout) {
            case "vectra" -> {
                var m = new Obj2IntHashMap<K>();
                yield new Objs<>(m::get, m::put, m::remove);
            }
            case "swiss" -> new SwissObj2Int<>();
            case "linear" -> new LinearObj2Int<>();
            case "hashed" -> new HashedObj2Int<>(0.75F);
            case "hashedHalf" -> new HashedObj2Int<>(0.5F);
            case "packed" -> new PackedObj2Int<>();
            case "fastutil" -> {
                var m = new Object2IntOpenHashMap<K>();
                yield new Objs<>(m::getInt, m::put, m::removeInt);
            }
            case "jdk" -> {
                var m = new HashMap<K, Integer>();
                yield new Objs<K>(k -> m.getOrDefault(k, 0), (k, v) -> orZero(m.put(k, v)), k -> orZero(m.remove(k)));
            }
            default -> throw new IllegalArgumentException(layout);
        };
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    interface Store<K> {

        int put(K key, int value);

    }

    private record Ints(IntUnaryOperator lookup, IntBinaryOperator store, IntUnaryOperator delete)
            implements IntIntTable {

        public int get(int key) {
            return lookup.applyAsInt(key);
        }

        public int put(int key, int value) {
            return store.applyAsInt(key, value);
        }

        public int remove(int key) {
            return delete.applyAsInt(key);
        }

    }

    private record Objs<K>(ToIntFunction<K> lookup, Store<K> store, ToIntFunction<K> delete) implements ObjIntTable<K> {

        public int get(K key) {
            return lookup.applyAsInt(key);
        }

        public int put(K key, int value) {
            return store.put(key, value);
        }

        public int remove(K key) {
            return delete.applyAsInt(key);
        }

    }

}
