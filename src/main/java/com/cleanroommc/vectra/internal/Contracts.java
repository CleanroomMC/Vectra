/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanMap;
import com.cleanroommc.vectra.api.map.chars.Char2ByteMap;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.map.chars.Char2FloatMap;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.map.chars.Char2LongMap;
import com.cleanroommc.vectra.api.map.chars.Char2ObjMap;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteMap;
import com.cleanroommc.vectra.api.map.doubles.Double2CharMap;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatMap;
import com.cleanroommc.vectra.api.map.doubles.Double2IntMap;
import com.cleanroommc.vectra.api.map.doubles.Double2LongMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortMap;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanMap;
import com.cleanroommc.vectra.api.map.floats.Float2ByteMap;
import com.cleanroommc.vectra.api.map.floats.Float2CharMap;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleMap;
import com.cleanroommc.vectra.api.map.floats.Float2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2IntMap;
import com.cleanroommc.vectra.api.map.floats.Float2LongMap;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.api.map.floats.Float2ShortMap;
import com.cleanroommc.vectra.api.map.ints.Int2BooleanMap;
import com.cleanroommc.vectra.api.map.ints.Int2ByteMap;
import com.cleanroommc.vectra.api.map.ints.Int2CharMap;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleMap;
import com.cleanroommc.vectra.api.map.ints.Int2FloatMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.ints.Int2ShortMap;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanMap;
import com.cleanroommc.vectra.api.map.longs.Long2ByteMap;
import com.cleanroommc.vectra.api.map.longs.Long2CharMap;
import com.cleanroommc.vectra.api.map.longs.Long2DoubleMap;
import com.cleanroommc.vectra.api.map.longs.Long2FloatMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2ShortMap;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteMap;
import com.cleanroommc.vectra.api.map.shorts.Short2CharMap;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleMap;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatMap;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.api.map.shorts.Short2LongMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ShortTable;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.set.refs.RefHashSet;
import com.cleanroommc.vectra.weak.refs.StampedWeakRefList;
import com.cleanroommc.vectra.weak.refs.WeakRefArrayList;

import java.util.Arrays;
import java.util.Map;

/**
 * {@code equals}, {@code hashCode} and {@code toString} written against the API interfaces, so every implementation of
 * one interface agrees with the others. Map hashes sum {@code hash(key) ^ hash(value)} over the entries, and set hashes
 * sum the element hashes, as {@link java.util.Map} and {@link java.util.Set} do.
 */
@SuppressWarnings("unchecked")
public final class Contracts {

    private Contracts() { }

    public static boolean equals(Int2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Int2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static <V> boolean equals(Int2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Long2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Long2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static <V> boolean equals(Long2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static <K> boolean equals(Obj2IntMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2IntMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2IntMap<K> other = (Obj2IntMap<K>) m;
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static <K> boolean equals(Obj2LongMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2LongMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2LongMap<K> other = (Obj2LongMap<K>) m;
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static <K, V> boolean equals(Obj2ObjMap<K, V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2ObjMap<?, ?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2ObjMap<K, V> other = (Obj2ObjMap<K, V>) m;
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static <E> boolean equals(ObjSet<E> set, Object o) {
        if (o == set) {
            return true;
        }
        return o instanceof ObjSet<?> other
                && compatibleKeys(set, other)
                && set.size() == other.size()
                && other.forEachWhile(e -> set.contains((E) e));
    }

    public static <E> boolean equals(ObjList<E> list, Object o) {
        if (o == list) {
            return true;
        }

        // A concurrent list can change size after the check, so each side is read once
        return o instanceof ObjList<?> other
                && list.size() == other.size()
                && Arrays.equals(list.toArray(), other.toArray());
    }

    public static boolean equals(IntInt2IntTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2IntTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            int value = it.value();
            if (other.getOrDefault(r, c, ~value) != value) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2LongTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2LongTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            long value = it.value();
            if (other.getOrDefault(r, c, ~value) != value) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2ObjTable<?> table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2ObjTable<?> other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            if (!it.value().equals(other.get(r, c))) {
                return false;
            }
        }
        return true;
    }

    public static <K> boolean equals(Obj2ByteMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2ByteMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2ByteMap<K> other = (Obj2ByteMap<K>) m;
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static <K> boolean equals(Obj2ShortMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2ShortMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2ShortMap<K> other = (Obj2ShortMap<K>) m;
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static <K> boolean equals(Obj2CharMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2CharMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2CharMap<K> other = (Obj2CharMap<K>) m;
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static <K> boolean equals(Obj2FloatMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2FloatMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2FloatMap<K> other = (Obj2FloatMap<K>) m;
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static <K> boolean equals(Obj2DoubleMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2DoubleMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2DoubleMap<K> other = (Obj2DoubleMap<K>) m;
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static <K> boolean equals(Obj2BooleanMap<K> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Obj2BooleanMap<?> m) || !compatibleKeys(map, m) || map.size() != m.size()) {
            return false;
        }
        Obj2BooleanMap<K> other = (Obj2BooleanMap<K>) m;
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static <V> boolean equals(Byte2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Byte2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Byte2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Byte2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Byte2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Byte2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Byte2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Byte2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Byte2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Byte2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static <V> boolean equals(Short2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Short2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Short2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Short2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Short2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Short2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Short2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Short2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Short2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Short2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static <V> boolean equals(Char2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Char2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Char2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Char2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Char2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Char2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Char2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Char2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Char2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Char2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static boolean equals(Int2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Int2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Int2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Int2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Int2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Int2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Int2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static boolean equals(Long2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Long2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Long2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Long2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Long2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Long2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Long2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static <V> boolean equals(Float2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Float2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Float2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Float2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Float2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Float2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Float2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Float2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Float2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Float2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static <V> boolean equals(Double2ObjMap<V> map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2ObjMap<?> other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> v.equals(other.get(k)));
    }

    public static boolean equals(Double2ByteMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2ByteMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (byte) (~v)) == v);
    }

    public static boolean equals(Double2ShortMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2ShortMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (short) (~v)) == v);
    }

    public static boolean equals(Double2CharMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2CharMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, (char) (~v)) == v);
    }

    public static boolean equals(Double2IntMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2IntMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Double2LongMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2LongMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.getOrDefault(k, ~v) == v);
    }

    public static boolean equals(Double2FloatMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2FloatMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Float.floatToIntBits(other.get(k)) == Float.floatToIntBits(v));
    }

    public static boolean equals(Double2DoubleMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2DoubleMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k)
                && Double.doubleToLongBits(other.get(k)) == Double.doubleToLongBits(v));
    }

    public static boolean equals(Double2BooleanMap map, Object o) {
        if (o == map) {
            return true;
        }
        if (!(o instanceof Double2BooleanMap other) || map.size() != other.size()) {
            return false;
        }
        return map.forEachWhile((k, v) -> other.containsKey(k) && other.get(k) == v);
    }

    public static boolean equals(IntInt2ByteTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2ByteTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            byte value = it.value();
            if (other.getOrDefault(r, c, (byte) (~value)) != value) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2ShortTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2ShortTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            short value = it.value();
            if (other.getOrDefault(r, c, (short) (~value)) != value) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2CharTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2CharTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            char value = it.value();
            if (other.getOrDefault(r, c, (char) (~value)) != value) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2FloatTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2FloatTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            float value = it.value();
            if (!other.contains(r, c) || Float.floatToIntBits(other.get(r, c)) != Float.floatToIntBits(value)) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2DoubleTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2DoubleTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            double value = it.value();
            if (!other.contains(r, c) || Double.doubleToLongBits(other.get(r, c)) != Double.doubleToLongBits(value)) {
                return false;
            }
        }
        return true;
    }

    public static boolean equals(IntInt2BooleanTable table, Object o) {
        if (o == table) {
            return true;
        }
        if (!(o instanceof IntInt2BooleanTable other) || table.size() != other.size()) {
            return false;
        }
        for (var it = table.cursor(); it.hasNext();) {
            it.next();
            int r = it.row();
            int c = it.column();
            boolean value = it.value();
            if (!other.contains(r, c) || other.get(r, c) != value) {
                return false;
            }
        }
        return true;
    }

    public static int hashCode(Int2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Int2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Long.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Int2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Long2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Long2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ Long.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Long2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ v.hashCode());
        return h[0];
    }

    public static <K> int hashCode(Obj2IntMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ v);
        return h[0];
    }

    public static <K> int hashCode(Obj2LongMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ Long.hashCode(v));
        return h[0];
    }

    public static <K, V> int hashCode(Obj2ObjMap<K, V> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ v.hashCode());
        return h[0];
    }

    public static <E> int hashCode(ObjSet<E> set) {
        Object semantics = keySemantics(set);
        int[] h = { 0 };
        set.forEach(e -> h[0] += keyHash(semantics, e));
        return h[0];
    }

    public static <E> int hashCode(ObjList<E> list) {
        int[] h = { 1 };
        list.forEach(e -> h[0] = 31 * h[0] + e.hashCode());
        return h[0];
    }

    public static int hashCode(IntInt2IntTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ v);
        return h[0];
    }

    public static int hashCode(IntInt2LongTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2ObjTable<?> table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ v.hashCode());
        return h[0];
    }

    public static <K> int hashCode(Obj2ByteMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ v);
        return h[0];
    }

    public static <K> int hashCode(Obj2ShortMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ v);
        return h[0];
    }

    public static <K> int hashCode(Obj2CharMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ v);
        return h[0];
    }

    public static <K> int hashCode(Obj2FloatMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ Float.hashCode(v));
        return h[0];
    }

    public static <K> int hashCode(Obj2DoubleMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ Double.hashCode(v));
        return h[0];
    }

    public static <K> int hashCode(Obj2BooleanMap<K> map) {
        Object semantics = keySemantics(map);
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += keyHash(semantics, k) ^ Boolean.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Byte2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Byte2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Byte2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Byte2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Byte2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Byte2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(Byte2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Byte2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Byte2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Boolean.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Short2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Short2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Short2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Short2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Short2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Short2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(Short2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Short2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Short2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Boolean.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Char2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Char2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Char2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Char2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Char2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Char2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(Char2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Char2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Char2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Boolean.hashCode(v));
        return h[0];
    }

    public static int hashCode(Int2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Int2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Int2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ v);
        return h[0];
    }

    public static int hashCode(Int2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Int2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Int2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += k ^ Boolean.hashCode(v));
        return h[0];
    }

    public static int hashCode(Long2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Long2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Long2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Long2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Long2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Long2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Long.hashCode(k) ^ Boolean.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Float2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Float2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Float2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Float2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Float2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Float2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(Float2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Float2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Float2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Float.hashCode(k) ^ Boolean.hashCode(v));
        return h[0];
    }

    public static <V> int hashCode(Double2ObjMap<V> map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ v.hashCode());
        return h[0];
    }

    public static int hashCode(Double2ByteMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Double2ShortMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Double2CharMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Double2IntMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ v);
        return h[0];
    }

    public static int hashCode(Double2LongMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ Long.hashCode(v));
        return h[0];
    }

    public static int hashCode(Double2FloatMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(Double2DoubleMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(Double2BooleanMap map) {
        int[] h = { 0 };
        map.forEach((k, v) -> h[0] += Double.hashCode(k) ^ Boolean.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2ByteTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Byte.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2ShortTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Short.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2CharTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Character.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2FloatTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Float.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2DoubleTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Double.hashCode(v));
        return h[0];
    }

    public static int hashCode(IntInt2BooleanTable table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * r + c) ^ Boolean.hashCode(v));
        return h[0];
    }

    /**
     * Returns a collection that a {@code Stamped} list can query under its lock. Another such list, or a view of the
     * same one, would take a lock of its own there, so sequences are copied. The copy compares elements as
     * {@code values} does.
     *
     * @param values the collection to query
     * @param <E>    the element type
     */
    public static <E> ObjCollection<E> withoutLock(ObjCollection<E> values) {
        if (values instanceof WeakRefArrayList || values instanceof StampedWeakRefList) {
            return new RefHashSet<>(values);
        }
        return values instanceof ObjSequence ? new ObjHashSet<>(values) : values;
    }

    public static String toString(Int2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Int2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Long2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2IntMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2LongMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K, V> String toString(Obj2ObjMap<K, V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(IntCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(LongCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static <E> String toString(ObjCollection<E> values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(IntInt2IntTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2LongTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2ObjTable<?> table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static <K> String toString(Obj2ByteMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2ShortMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2CharMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2FloatMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2DoubleMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <K> String toString(Obj2BooleanMap<K> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Byte2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Byte2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Short2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Short2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Char2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Char2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Int2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Long2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Float2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Float2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static <V> String toString(Double2ObjMap<V> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2ByteMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2ShortMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2CharMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2IntMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2LongMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2FloatMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2DoubleMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(Double2BooleanMap map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append(sb.length() > 1 ? ", " : "").append(k).append('=').append(v));
        return sb.append('}').toString();
    }

    public static String toString(ByteCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(ShortCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(CharCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(FloatCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(DoubleCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(BooleanCollection values) {
        StringBuilder sb = new StringBuilder("[");
        values.forEach(e -> sb.append(sb.length() > 1 ? ", " : "").append(e));
        return sb.append(']').toString();
    }

    public static String toString(IntInt2ByteTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2ShortTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2CharTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2FloatTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2DoubleTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static String toString(IntInt2BooleanTable table) {
        StringBuilder out = new StringBuilder("{");
        table.forEach((r, c, v) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(r).append(", ").append(c).append(")=").append(v);
        });
        return out.append('}').toString();
    }

    public static Object keySemantics(Object collection) {
        return collection instanceof KeySemantics keys ? keys.keySemantics() : null;
    }

    public static boolean compatibleKeys(Object a, Object b) {
        return keySemantics(a) == keySemantics(b);
    }

    public static <K, V> Map.Entry<K, V> entry(Object semantics, K key, V value) {
        return semantics == null ? Map.entry(key, value) : new KeyedEntry<>(semantics, key, value);
    }

    public static int keyHash(Object semantics, Object key) {
        if (semantics == KeySemantics.Identity.class) {
            return System.identityHashCode(key);
        }
        return semantics == null ? key.hashCode() : ((HashStrategy<Object>) semantics).hashCode(key);
    }

    private record KeyedEntry<K, V>(Object keySemantics, K key, V value) implements Map.Entry<K, V>, KeySemantics {

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof Map.Entry<?, ?> other) || !compatibleKeys(this, other)) {
                return false;
            }
            Object otherKey = other.getKey();
            boolean equalKeys = keySemantics == KeySemantics.Identity.class
                    ? key == otherKey
                    : ((HashStrategy<Object>) keySemantics).equals(key, otherKey);
            return equalKeys && value.equals(other.getValue());
        }

        @Override
        public int hashCode() {
            return keyHash(keySemantics, key) ^ value.hashCode();
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }

    }

}
