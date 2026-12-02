/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.bimap.ints.Int2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2LongBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2IntBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2LongBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ObjBiMap;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntOrderedMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntSortedMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongOrderedMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongSortedMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjOrderedMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjSortedMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntOrderedMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntSortedMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongOrderedMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongSortedMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjOrderedMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjSortedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntOrderedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntSortedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongOrderedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongSortedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjOrderedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjSortedMap;
import com.cleanroommc.vectra.api.multimap.ints.Int2IntMultimap;
import com.cleanroommc.vectra.api.multimap.ints.Int2LongMultimap;
import com.cleanroommc.vectra.api.multimap.ints.Int2ObjMultimap;
import com.cleanroommc.vectra.api.multimap.longs.Long2IntMultimap;
import com.cleanroommc.vectra.api.multimap.longs.Long2LongMultimap;
import com.cleanroommc.vectra.api.multimap.longs.Long2ObjMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2IntMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2LongMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ObjMultimap;
import com.cleanroommc.vectra.api.queue.ints.IntPriorityQueue;
import com.cleanroommc.vectra.api.queue.ints.IntSequence;
import com.cleanroommc.vectra.api.queue.longs.LongPriorityQueue;
import com.cleanroommc.vectra.api.queue.longs.LongSequence;
import com.cleanroommc.vectra.api.queue.objs.ObjPriorityQueue;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.set.ints.IntOrderedSet;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.ints.IntSortedSet;
import com.cleanroommc.vectra.api.set.longs.LongOrderedSet;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.api.set.longs.LongSortedSet;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ObjTable;
import com.cleanroommc.vectra.bimap.ints.Int2IntHashBiMap;
import com.cleanroommc.vectra.bimap.ints.Int2LongHashBiMap;
import com.cleanroommc.vectra.bimap.ints.Int2ObjHashBiMap;
import com.cleanroommc.vectra.bimap.longs.Long2IntHashBiMap;
import com.cleanroommc.vectra.bimap.longs.Long2LongHashBiMap;
import com.cleanroommc.vectra.bimap.longs.Long2ObjHashBiMap;
import com.cleanroommc.vectra.bimap.objs.Obj2IntHashBiMap;
import com.cleanroommc.vectra.bimap.objs.Obj2LongHashBiMap;
import com.cleanroommc.vectra.bimap.objs.Obj2ObjHashBiMap;
import com.cleanroommc.vectra.enums.Enum2IntMap;
import com.cleanroommc.vectra.enums.Enum2LongMap;
import com.cleanroommc.vectra.enums.Enum2ObjMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2IntMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2LongMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2ObjMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntSet;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2IntMap;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2LongMap;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2ObjMap;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongSet;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2IntMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2LongMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ObjMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjSet;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.list.longs.LongArrayList;
import com.cleanroommc.vectra.list.objs.ObjArrayList;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2IntLinkedMap;
import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.map.ints.Int2LongLinkedMap;
import com.cleanroommc.vectra.map.ints.Int2LongTreeMap;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.map.ints.Int2ObjLinkedMap;
import com.cleanroommc.vectra.map.ints.Int2ObjTreeMap;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2IntLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2IntTreeMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2LongLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2LongTreeMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2ObjTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2IntTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2LongTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjTreeMap;
import com.cleanroommc.vectra.multimap.ints.Int2IntListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2IntSetMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2LongListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2LongSetMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2ObjListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2ObjSetMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2IntListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2IntSetMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2LongListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2LongSetMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjSetMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2IntListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2IntSetMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2LongListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2LongSetMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjSetMultimap;
import com.cleanroommc.vectra.queue.ints.IntArrayDeque;
import com.cleanroommc.vectra.queue.ints.IntHeapPriorityQueue;
import com.cleanroommc.vectra.queue.longs.LongArrayDeque;
import com.cleanroommc.vectra.queue.longs.LongHeapPriorityQueue;
import com.cleanroommc.vectra.queue.objs.ObjArrayDeque;
import com.cleanroommc.vectra.queue.objs.ObjHeapPriorityQueue;
import com.cleanroommc.vectra.set.ints.IntBitSet;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.ints.IntLinkedSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;
import com.cleanroommc.vectra.set.longs.LongLinkedSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;
import com.cleanroommc.vectra.table.ints.IntInt2IntHashTable;
import com.cleanroommc.vectra.table.ints.IntInt2LongHashTable;
import com.cleanroommc.vectra.table.ints.IntInt2ObjHashTable;
import com.cleanroommc.vectra.table.ints.IntLong2IntHashTable;
import com.cleanroommc.vectra.table.ints.IntLong2LongHashTable;
import com.cleanroommc.vectra.table.ints.IntLong2ObjHashTable;
import com.cleanroommc.vectra.table.ints.IntObj2IntHashTable;
import com.cleanroommc.vectra.table.ints.IntObj2LongHashTable;
import com.cleanroommc.vectra.table.ints.IntObj2ObjHashTable;
import com.cleanroommc.vectra.table.longs.LongInt2IntHashTable;
import com.cleanroommc.vectra.table.longs.LongInt2LongHashTable;
import com.cleanroommc.vectra.table.longs.LongInt2ObjHashTable;
import com.cleanroommc.vectra.table.longs.LongLong2IntHashTable;
import com.cleanroommc.vectra.table.longs.LongLong2LongHashTable;
import com.cleanroommc.vectra.table.longs.LongLong2ObjHashTable;
import com.cleanroommc.vectra.table.longs.LongObj2IntHashTable;
import com.cleanroommc.vectra.table.longs.LongObj2LongHashTable;
import com.cleanroommc.vectra.table.longs.LongObj2ObjHashTable;
import com.cleanroommc.vectra.table.objs.ObjInt2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjInt2LongHashTable;
import com.cleanroommc.vectra.table.objs.ObjInt2ObjHashTable;
import com.cleanroommc.vectra.table.objs.ObjLong2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjLong2LongHashTable;
import com.cleanroommc.vectra.table.objs.ObjLong2ObjHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2LongHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2ObjHashTable;

import java.util.Comparator;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/**
 * {@link Collector}s into Vectra collections. Each element is unboxed by a mapping function, so nothing boxes on the
 * way in. Primitive streams need no collector: {@code intStream.collect(IntArrayList::new, IntArrayList::add,
 * IntArrayList::addAll)}.
 *
 * <p>Map collectors throw {@link IllegalStateException} on duplicate keys, as {@link
 * java.util.stream.Collectors#toMap(Function, Function)} does. The {@code toImmutable} collectors return unmodifiable
 * collections, as {@link java.util.stream.Collectors#toUnmodifiableList()} does. Sets and maps hand their table over
 * without a copy.
 */
public final class VectraCollectors {

    private VectraCollectors() { }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new mutable {@link IntList}. The list keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new mutable {@link IntList}
     */
    public static <T> Collector<T, ?, IntList> toIntList(ToIntFunction<? super T> mapper) {
        return Collector.of(IntArrayList::new, (list, t) -> list.add(mapper.applyAsInt(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new mutable {@link LongList}. The list keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new mutable {@link LongList}
     */
    public static <T> Collector<T, ?, LongList> toLongList(ToLongFunction<? super T> mapper) {
        return Collector.of(LongArrayList::new, (list, t) -> list.add(mapper.applyAsLong(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new mutable {@link IntSet}. Duplicates are dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new mutable {@link IntSet}
     */
    public static <T> Collector<T, ?, IntSet> toIntSet(ToIntFunction<? super T> mapper) {
        return Collector.of(IntHashSet::new, (set, t) -> set.add(mapper.applyAsInt(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new mutable {@link LongSet}. Duplicates are dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new mutable {@link LongSet}
     */
    public static <T> Collector<T, ?, LongSet> toLongSet(ToLongFunction<? super T> mapper) {
        return Collector.of(LongHashSet::new, (set, t) -> set.add(mapper.applyAsLong(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Int2IntMap}, with keys and
     * values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Int2IntMap}
     */
    public static <T> Collector<T, ?, Int2IntMap> toInt2IntMap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Int2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Int2LongMap}
     */
    public static <T> Collector<T, ?, Int2LongMap> toInt2LongMap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Int2ObjMap}, with keys and
     * values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Int2ObjMap}
     */
    public static <T, V> Collector<T, ?, Int2ObjMap<V>> toInt2ObjMap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Long2IntMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Long2IntMap}
     */
    public static <T> Collector<T, ?, Long2IntMap> toLong2IntMap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Long2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Long2LongMap}
     */
    public static <T> Collector<T, ?, Long2LongMap> toLong2LongMap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Long2ObjMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Long2ObjMap}
     */
    public static <T, V> Collector<T, ?, Long2ObjMap<V>> toLong2ObjMap(ToLongFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Obj2IntMap}, with keys and
     * values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Obj2IntMap}
     */
    public static <T, K> Collector<T, ?, Obj2IntMap<K>> toObj2IntMap(Function<? super T, ? extends K> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntHashMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Obj2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Obj2LongMap}
     */
    public static <T, K> Collector<T, ?, Obj2LongMap<K>> toObj2LongMap(Function<? super T, ? extends K> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongHashMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into an
     * unmodifiable {@link IntList}. The list keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into an unmodifiable {@link IntList}
     */
    public static <T> Collector<T, ?, IntList> toImmutableIntList(ToIntFunction<? super T> mapper) {
        return Collectors.collectingAndThen(toIntList(mapper), IntList::copyOf);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into an
     * unmodifiable {@link LongList}. The list keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into an unmodifiable {@link LongList}
     */
    public static <T> Collector<T, ?, LongList> toImmutableLongList(ToLongFunction<? super T> mapper) {
        return Collectors.collectingAndThen(toLongList(mapper), LongList::copyOf);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into an
     * unmodifiable {@link IntSet}. Duplicates are dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into an unmodifiable {@link IntSet}
     */
    public static <T> Collector<T, ?, IntSet> toImmutableIntSet(ToIntFunction<? super T> mapper) {
        return Collector.of(IntHashSet::new, (set, t) -> set.add(mapper.applyAsInt(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                ImmutableIntSet::wrap, Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into an
     * unmodifiable {@link LongSet}. Duplicates are dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into an unmodifiable {@link LongSet}
     */
    public static <T> Collector<T, ?, LongSet> toImmutableLongSet(ToLongFunction<? super T> mapper) {
        return Collector.of(LongHashSet::new, (set, t) -> set.add(mapper.applyAsLong(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                ImmutableLongSet::wrap, Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Int2IntMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Int2IntMap}
     */
    public static <T> Collector<T, ?, Int2IntMap> toImmutableInt2IntMap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableInt2IntMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Int2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Int2LongMap}
     */
    public static <T> Collector<T, ?, Int2LongMap> toImmutableInt2LongMap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableInt2LongMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Int2ObjMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Int2ObjMap}
     */
    public static <T, V> Collector<T, ?, Int2ObjMap<V>> toImmutableInt2ObjMap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.<T, Int2ObjHashMap<V>, Int2ObjMap<V>>of(Int2ObjHashMap::new, (map, t) -> putUnique(map,
                        keyMapper.applyAsInt(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableInt2ObjMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Long2IntMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Long2IntMap}
     */
    public static <T> Collector<T, ?, Long2IntMap> toImmutableLong2IntMap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableLong2IntMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Long2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Long2LongMap}
     */
    public static <T> Collector<T, ?, Long2LongMap> toImmutableLong2LongMap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongHashMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableLong2LongMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Long2ObjMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Long2ObjMap}
     */
    public static <T, V> Collector<T, ?, Long2ObjMap<V>> toImmutableLong2ObjMap(ToLongFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.<T, Long2ObjHashMap<V>, Long2ObjMap<V>>of(Long2ObjHashMap::new, (map, t) -> putUnique(map,
                        keyMapper.applyAsLong(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableLong2ObjMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Obj2IntMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Obj2IntMap}
     */
    public static <T, K> Collector<T, ?, Obj2IntMap<K>> toImmutableObj2IntMap(
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.<T, Obj2IntHashMap<K>, Obj2IntMap<K>>of(Obj2IntHashMap::new, (map, t) -> putUnique(map,
                        keyMapper.apply(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableObj2IntMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Obj2LongMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Obj2LongMap}
     */
    public static <T, K> Collector<T, ?, Obj2LongMap<K>> toImmutableObj2LongMap(
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.<T, Obj2LongHashMap<K>, Obj2LongMap<K>>of(Obj2LongHashMap::new, (map, t) -> putUnique(map,
                        keyMapper.apply(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableObj2LongMap::wrap);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link IntBitSet}. Duplicates are dropped and the collector is unordered. Values must not be negative.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new {@link IntBitSet}
     */
    public static <T> Collector<T, ?, IntBitSet> toIntBitSet(ToIntFunction<? super T> mapper) {
        return Collector.of(IntBitSet::new, (c, t) -> c.add(mapper.applyAsInt(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link IntLinkedSet}. Duplicates are dropped and the set keeps first encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new {@link IntOrderedSet}
     */
    public static <T> Collector<T, ?, IntOrderedSet> toIntOrderedSet(ToIntFunction<? super T> mapper) {
        return Collector.of(IntLinkedSet::new, (c, t) -> c.add(mapper.applyAsInt(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link IntTreeSet}. Duplicates are dropped and the set sorts in natural order, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new {@link IntSortedSet}
     */
    public static <T> Collector<T, ?, IntSortedSet> toIntSortedSet(ToIntFunction<? super T> mapper) {
        return Collector.of(IntTreeSet::new, (c, t) -> c.add(mapper.applyAsInt(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link IntArrayDeque}. The deque keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new {@link IntSequence}
     */
    public static <T> Collector<T, ?, IntSequence> toIntSequence(ToIntFunction<? super T> mapper) {
        return Collector.of(IntArrayDeque::new, (c, t) -> c.add(mapper.applyAsInt(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link IntHeapPriorityQueue}. The queue orders by natural order, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code int} from each element
     * @return a collector into a new {@link IntPriorityQueue}
     */
    public static <T> Collector<T, ?, IntPriorityQueue> toIntPriorityQueue(ToIntFunction<? super T> mapper) {
        return Collector.of(IntHeapPriorityQueue::new, (c, t) -> c.add(mapper.applyAsInt(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link LongLinkedSet}. Duplicates are dropped and the set keeps first encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new {@link LongOrderedSet}
     */
    public static <T> Collector<T, ?, LongOrderedSet> toLongOrderedSet(ToLongFunction<? super T> mapper) {
        return Collector.of(LongLinkedSet::new, (c, t) -> c.add(mapper.applyAsLong(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link LongTreeSet}. Duplicates are dropped and the set sorts in natural order, so the collector is
     * unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new {@link LongSortedSet}
     */
    public static <T> Collector<T, ?, LongSortedSet> toLongSortedSet(ToLongFunction<? super T> mapper) {
        return Collector.of(LongTreeSet::new, (c, t) -> c.add(mapper.applyAsLong(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link LongArrayDeque}. The deque keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new {@link LongSequence}
     */
    public static <T> Collector<T, ?, LongSequence> toLongSequence(ToLongFunction<? super T> mapper) {
        return Collector.of(LongArrayDeque::new, (c, t) -> c.add(mapper.applyAsLong(t)), (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that unboxes each input element with {@code mapper} and collects the results into a
     * new {@link LongHeapPriorityQueue}. The queue orders by natural order, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param mapper a function that extracts the {@code long} from each element
     * @return a collector into a new {@link LongPriorityQueue}
     */
    public static <T> Collector<T, ?, LongPriorityQueue> toLongPriorityQueue(ToLongFunction<? super T> mapper) {
        return Collector.of(LongHeapPriorityQueue::new, (c, t) -> c.add(mapper.applyAsLong(t)), (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2IntLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2IntLinkedMap}
     */
    public static <T> Collector<T, ?, Int2IntOrderedMap> toInt2IntOrderedMap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2LongLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2LongLinkedMap}
     */
    public static <T> Collector<T, ?, Int2LongOrderedMap> toInt2LongOrderedMap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2ObjLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2ObjLinkedMap}
     */
    public static <T, V> Collector<T, ?, Int2ObjOrderedMap<V>> toInt2ObjOrderedMap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2IntLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2IntLinkedMap}
     */
    public static <T> Collector<T, ?, Long2IntOrderedMap> toLong2IntOrderedMap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2LongLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2LongLinkedMap}
     */
    public static <T> Collector<T, ?, Long2LongOrderedMap> toLong2LongOrderedMap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2ObjLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2ObjLinkedMap}
     */
    public static <T, V> Collector<T, ?, Long2ObjOrderedMap<V>> toLong2ObjOrderedMap(
            ToLongFunction<? super T> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjLinkedMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2IntLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2IntLinkedMap}
     */
    public static <T, K> Collector<T, ?, Obj2IntOrderedMap<K>> toObj2IntOrderedMap(
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntLinkedMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2LongLinkedMap}, with keys
     * and values from the mapping functions. The map keeps first encounter order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2LongLinkedMap}
     */
    public static <T, K> Collector<T, ?, Obj2LongOrderedMap<K>> toObj2LongOrderedMap(
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongLinkedMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2IntTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2IntTreeMap}
     */
    public static <T> Collector<T, ?, Int2IntSortedMap> toInt2IntSortedMap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2LongTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2LongTreeMap}
     */
    public static <T> Collector<T, ?, Int2LongSortedMap> toInt2LongSortedMap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2ObjTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2ObjTreeMap}
     */
    public static <T, V> Collector<T, ?, Int2ObjSortedMap<V>> toInt2ObjSortedMap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2IntTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2IntTreeMap}
     */
    public static <T> Collector<T, ?, Long2IntSortedMap> toLong2IntSortedMap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2LongTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2LongTreeMap}
     */
    public static <T> Collector<T, ?, Long2LongSortedMap> toLong2LongSortedMap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2ObjTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2ObjTreeMap}
     */
    public static <T, V> Collector<T, ?, Long2ObjSortedMap<V>> toLong2ObjSortedMap(ToLongFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjTreeMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2IntTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2IntTreeMap}
     */
    public static <T, K> Collector<T, ?, Obj2IntSortedMap<K>> toObj2IntSortedMap(
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntTreeMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2LongTreeMap}, with keys and
     * values from the mapping functions. The map sorts keys in natural order.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2LongTreeMap}
     */
    public static <T, K> Collector<T, ?, Obj2LongSortedMap<K>> toObj2LongSortedMap(
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongTreeMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2IntHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2IntHashBiMap}
     */
    public static <T> Collector<T, ?, Int2IntBiMap> toInt2IntBiMap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2LongHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2LongHashBiMap}
     */
    public static <T> Collector<T, ?, Int2LongBiMap> toInt2LongBiMap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2ObjHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2ObjHashBiMap}
     */
    public static <T, V> Collector<T, ?, Int2ObjBiMap<V>> toInt2ObjBiMap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsInt(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2IntHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2IntHashBiMap}
     */
    public static <T> Collector<T, ?, Long2IntBiMap> toLong2IntBiMap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2LongHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2LongHashBiMap}
     */
    public static <T> Collector<T, ?, Long2LongBiMap> toLong2LongBiMap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2ObjHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2ObjHashBiMap}
     */
    public static <T, V> Collector<T, ?, Long2ObjBiMap<V>> toLong2ObjBiMap(ToLongFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjHashBiMap::new, (map, t) -> putUnique(map, keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2IntHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2IntHashBiMap}
     */
    public static <T, K> Collector<T, ?, Obj2IntBiMap<K>> toObj2IntBiMap(Function<? super T, ? extends K> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntHashBiMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2LongHashBiMap}, with keys and
     * values from the mapping functions. If two elements map to the same value, the bimap throws {@link
     * IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2LongHashBiMap}
     */
    public static <T, K> Collector<T, ?, Obj2LongBiMap<K>> toObj2LongBiMap(Function<? super T, ? extends K> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongHashBiMap::new, (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2IntListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2IntListMultimap}
     */
    public static <T> Collector<T, ?, Int2IntMultimap> toInt2IntListMultimap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntListMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2LongListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2LongListMultimap}
     */
    public static <T> Collector<T, ?, Int2LongMultimap> toInt2LongListMultimap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongListMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2ObjListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2ObjListMultimap}
     */
    public static <T, V> Collector<T, ?, Int2ObjMultimap<V>> toInt2ObjListMultimap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjListMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2IntListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2IntListMultimap}
     */
    public static <T> Collector<T, ?, Long2IntMultimap> toLong2IntListMultimap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntListMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2LongListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2LongListMultimap}
     */
    public static <T> Collector<T, ?, Long2LongMultimap> toLong2LongListMultimap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongListMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2ObjListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included. A
     * {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2ObjListMultimap}
     */
    public static <T, V> Collector<T, ?, Long2ObjMultimap<V>> toLong2ObjListMultimap(
            ToLongFunction<? super T> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjListMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2IntListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2IntListMultimap}
     */
    public static <T, K> Collector<T, ?, Obj2IntMultimap<K>> toObj2IntListMultimap(
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntListMultimap::new, (map, t) -> map.put(keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2LongListMultimap}, with
     * keys and values from the mapping functions. Each key keeps its values in encounter order, duplicates included. A
     * {@code null} key throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2LongListMultimap}
     */
    public static <T, K> Collector<T, ?, Obj2LongMultimap<K>> toObj2LongListMultimap(
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongListMultimap::new, (map, t) -> map.put(keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2IntSetMultimap}, with keys
     * and values from the mapping functions. Each key holds each value at most once.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2IntSetMultimap}
     */
    public static <T> Collector<T, ?, Int2IntMultimap> toInt2IntSetMultimap(ToIntFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Int2IntSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2LongSetMultimap}, with
     * keys and values from the mapping functions. Each key holds each value at most once.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2LongSetMultimap}
     */
    public static <T> Collector<T, ?, Int2LongMultimap> toInt2LongSetMultimap(ToIntFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Int2LongSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Int2ObjSetMultimap}, with keys
     * and values from the mapping functions. Each key holds each value at most once. A {@code null} value throws {@link
     * NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Int2ObjSetMultimap}
     */
    public static <T, V> Collector<T, ?, Int2ObjMultimap<V>> toInt2ObjSetMultimap(ToIntFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Int2ObjSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsInt(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2IntSetMultimap}, with
     * keys and values from the mapping functions. Each key holds each value at most once.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2IntSetMultimap}
     */
    public static <T> Collector<T, ?, Long2IntMultimap> toLong2IntSetMultimap(ToLongFunction<? super T> keyMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(Long2IntSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2LongSetMultimap}, with
     * keys and values from the mapping functions. Each key holds each value at most once.
     *
     * @param <T> the type of the input elements
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2LongSetMultimap}
     */
    public static <T> Collector<T, ?, Long2LongMultimap> toLong2LongSetMultimap(ToLongFunction<? super T> keyMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(Long2LongSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Long2ObjSetMultimap}, with
     * keys and values from the mapping functions. Each key holds each value at most once. A {@code null} value throws
     * {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Long2ObjSetMultimap}
     */
    public static <T, V> Collector<T, ?, Long2ObjMultimap<V>> toLong2ObjSetMultimap(ToLongFunction<? super T> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Long2ObjSetMultimap::new, (map, t) -> map.put(keyMapper.applyAsLong(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2IntSetMultimap}, with keys
     * and values from the mapping functions. Each key holds each value at most once. A {@code null} key throws {@link
     * NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2IntSetMultimap}
     */
    public static <T, K> Collector<T, ?, Obj2IntMultimap<K>> toObj2IntSetMultimap(
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(Obj2IntSetMultimap::new, (map, t) -> map.put(keyMapper.apply(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2LongSetMultimap}, with
     * keys and values from the mapping functions. Each key holds each value at most once. A {@code null} key throws
     * {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2LongSetMultimap}
     */
    public static <T, K> Collector<T, ?, Obj2LongMultimap<K>> toObj2LongSetMultimap(
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(Obj2LongSetMultimap::new, (map, t) -> map.put(keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Enum2IntMap} for the
     * constants of {@code keyType}, with keys and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyType the enum class of the keys
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Enum2IntMap}
     */
    public static <T, K extends Enum<K>> Collector<T, ?, Obj2IntMap<K>> toEnum2IntMap(Class<K> keyType,
            Function<? super T, ? extends K> keyMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(() -> new Enum2IntMap<>(keyType), (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Enum2LongMap} for the
     * constants of {@code keyType}, with keys and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param keyType the enum class of the keys
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Enum2LongMap}
     */
    public static <T, K extends Enum<K>> Collector<T, ?, Obj2LongMap<K>> toEnum2LongMap(Class<K> keyType,
            Function<? super T, ? extends K> keyMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(() -> new Enum2LongMap<>(keyType), (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntInt2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntInt2IntHashTable}
     */
    public static <T> Collector<T, ?, IntInt2IntTable> toIntInt2IntTable(ToIntFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(IntInt2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntInt2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntInt2LongHashTable}
     */
    public static <T> Collector<T, ?, IntInt2LongTable> toIntInt2LongTable(ToIntFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(IntInt2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntInt2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntInt2ObjHashTable}
     */
    public static <T, V> Collector<T, ?, IntInt2ObjTable<V>> toIntInt2ObjTable(ToIntFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(IntInt2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsInt(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongLong2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongLong2IntHashTable}
     */
    public static <T> Collector<T, ?, LongLong2IntTable> toLongLong2IntTable(ToLongFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(LongLong2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongLong2LongHashTable}, with
     * rows, columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongLong2LongHashTable}
     */
    public static <T> Collector<T, ?, LongLong2LongTable> toLongLong2LongTable(ToLongFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(LongLong2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongLong2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongLong2ObjHashTable}
     */
    public static <T, V> Collector<T, ?, LongLong2ObjTable<V>> toLongLong2ObjTable(ToLongFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(LongLong2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsLong(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjObj2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjObj2IntHashTable}
     */
    public static <T, R, C> Collector<T, ?, ObjObj2IntTable<R, C>> toObjObj2IntTable(
            Function<? super T, ? extends R> rowMapper, Function<? super T, ? extends C> columnMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(ObjObj2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.apply(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjObj2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjObj2LongHashTable}
     */
    public static <T, R, C> Collector<T, ?, ObjObj2LongTable<R, C>> toObjObj2LongTable(
            Function<? super T, ? extends R> rowMapper, Function<? super T, ? extends C> columnMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(ObjObj2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.apply(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjList}. The list keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjList}
     */
    public static <T> Collector<T, ?, ObjList<T>> toObjList() {
        return Collector.<T, ObjList<T>>of(ObjArrayList::new, ObjList::add, (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjSet}. Duplicates are dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjSet}
     */
    public static <T> Collector<T, ?, ObjSet<T>> toObjSet() {
        return Collector.<T, ObjSet<T>>of(ObjHashSet::new, ObjSet::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjOrderedSet}. Duplicates are dropped and the set keeps first encounter order.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjOrderedSet}
     */
    public static <T> Collector<T, ?, ObjOrderedSet<T>> toObjOrderedSet() {
        return Collector.<T, ObjOrderedSet<T>>of(ObjLinkedSet::new, ObjOrderedSet::add, (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjSortedSet}. Duplicates are dropped and the set sorts in natural order, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjSortedSet}
     */
    public static <T> Collector<T, ?, ObjSortedSet<T>> toObjSortedSet() {
        return Collector.<T, ObjSortedSet<T>>of(ObjTreeSet::new, ObjSortedSet::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjSortedSet}. Duplicates are dropped and the set sorts by {@code comparator}, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param comparator the order of the elements
     * @return a collector into a new mutable {@link ObjSortedSet}
     */
    public static <T> Collector<T, ?, ObjSortedSet<T>> toObjSortedSet(Comparator<? super T> comparator) {
        return Collector.<T, ObjSortedSet<T>>of(() -> new ObjTreeSet<>(comparator), ObjSortedSet::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjSequence}. The deque keeps encounter order.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjSequence}
     */
    public static <T> Collector<T, ?, ObjSequence<T>> toObjSequence() {
        return Collector.<T, ObjSequence<T>>of(ObjArrayDeque::new, ObjSequence::add, (a, b) -> {
            a.addAll(b);
            return a;
        });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjPriorityQueue}. The queue orders by natural order, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @return a collector into a new mutable {@link ObjPriorityQueue}
     */
    public static <T> Collector<T, ?, ObjPriorityQueue<T>> toObjPriorityQueue() {
        return Collector.<T, ObjPriorityQueue<T>>of(ObjHeapPriorityQueue::new, ObjPriorityQueue::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link ObjPriorityQueue}. The queue orders by {@code comparator}, so the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @param comparator the order of the elements
     * @return a collector into a new mutable {@link ObjPriorityQueue}
     */
    public static <T> Collector<T, ?, ObjPriorityQueue<T>> toObjPriorityQueue(Comparator<? super T> comparator) {
        return Collector.<T, ObjPriorityQueue<T>>of(() -> new ObjHeapPriorityQueue<>(comparator), ObjPriorityQueue::add,
                (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link ObjList}. The list keeps
     * encounter order.
     *
     * @param <T> the type of the input elements
     * @return a collector into an unmodifiable {@link ObjList}
     */
    public static <T> Collector<T, ?, ObjList<T>> toImmutableObjList() {
        return Collectors.collectingAndThen(toObjList(), ObjList::copyOf);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link ObjSet}. Duplicates are
     * dropped and the collector is unordered.
     *
     * @param <T> the type of the input elements
     * @return a collector into an unmodifiable {@link ObjSet}
     */
    public static <T> Collector<T, ?, ObjSet<T>> toImmutableObjSet() {
        return Collector.<T, ObjHashSet<T>, ObjSet<T>>of(ObjHashSet::new, ObjHashSet::add, (a, b) -> {
                    a.addAll(b);
                    return a;
                },
                ImmutableObjSet::wrap, Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new mutable {@link Obj2ObjMap}, with keys and values from
     * the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key or value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new mutable {@link Obj2ObjMap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjMap<K, V>> toObj2ObjMap(Function<? super T, ? extends K> keyMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjHashMap::new, (map, t) -> putUnique(map, keyMapper.apply(t), valueMapper.apply(t)), (
                        a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2ObjLinkedMap}, with keys and values from
     * the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key or value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2ObjLinkedMap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjOrderedMap<K, V>> toObj2ObjOrderedMap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjLinkedMap::new, (map, t) -> putUnique(map, keyMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2ObjTreeMap}, with keys and values from
     * the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key or value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2ObjTreeMap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjSortedMap<K, V>> toObj2ObjSortedMap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjTreeMap::new, (map, t) -> putUnique(map, keyMapper.apply(t), valueMapper.apply(t)), (
                        a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2ObjHashBiMap}, with keys and values from
     * the mapping functions. If two elements map to the same value, the bimap throws {@link IllegalArgumentException}.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key or value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2ObjHashBiMap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjBiMap<K, V>> toObj2ObjBiMap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjHashBiMap::new, (map, t) -> putUnique(map, keyMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into an unmodifiable {@link Obj2ObjMap}, with keys
     * and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs. A
     * {@code null} key or value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into an unmodifiable {@link Obj2ObjMap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjMap<K, V>> toImmutableObj2ObjMap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.<T, Obj2ObjHashMap<K, V>, Obj2ObjMap<K, V>>of(Obj2ObjHashMap::new, (map, t) -> putUnique(map,
                        keyMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                },
                ImmutableObj2ObjMap::wrap);
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2ObjListMultimap}, with keys
     * and values from the mapping functions. Each key keeps its values in encounter order, duplicates included. A {@code null} key or value throws
     * {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2ObjListMultimap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjMultimap<K, V>> toObj2ObjListMultimap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjListMultimap::new, (map, t) -> map.put(keyMapper.apply(t), valueMapper.apply(t)), (a,
                        b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Obj2ObjSetMultimap}, with keys
     * and values from the mapping functions. Each key holds each value at most once. A {@code null} key or value throws
     * {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Obj2ObjSetMultimap}
     */
    public static <T, K, V> Collector<T, ?, Obj2ObjMultimap<K, V>> toObj2ObjSetMultimap(
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(Obj2ObjSetMultimap::new, (map, t) -> map.put(keyMapper.apply(t), valueMapper.apply(t)), (a,
                        b) -> {
                    b.forEach(a::put);
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link Enum2ObjMap} for the
     * constants of {@code keyType}, with keys and values from the mapping functions.
     *
     * <p>If two elements map to the same key, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <K> the key type
     * @param <V> the value type
     * @param keyType the enum class of the keys
     * @param keyMapper a function that extracts the key from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link Enum2ObjMap}
     */
    public static <T, K extends Enum<K>, V> Collector<T, ?, Obj2ObjMap<K, V>> toEnum2ObjMap(Class<K> keyType,
            Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(() -> new Enum2ObjMap<>(keyType), (map, t) -> putUnique(map, keyMapper.apply(t),
                        valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((k, v) -> putUnique(a, k, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntLong2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntLong2IntHashTable}
     */
    public static <T> Collector<T, ?, IntLong2IntTable> toIntLong2IntTable(ToIntFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(IntLong2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntLong2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntLong2LongHashTable}
     */
    public static <T> Collector<T, ?, IntLong2LongTable> toIntLong2LongTable(ToIntFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(IntLong2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntLong2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntLong2ObjHashTable}
     */
    public static <T, V> Collector<T, ?, IntLong2ObjTable<V>> toIntLong2ObjTable(ToIntFunction<? super T> rowMapper,
            ToLongFunction<? super T> columnMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(IntLong2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.applyAsLong(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntObj2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntObj2IntHashTable}
     */
    public static <T, C> Collector<T, ?, IntObj2IntTable<C>> toIntObj2IntTable(ToIntFunction<? super T> rowMapper,
            Function<? super T, ? extends C> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(IntObj2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.apply(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntObj2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntObj2LongHashTable}
     */
    public static <T, C> Collector<T, ?, IntObj2LongTable<C>> toIntObj2LongTable(ToIntFunction<? super T> rowMapper,
            Function<? super T, ? extends C> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(IntObj2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.apply(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link IntObj2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link IntObj2ObjHashTable}
     */
    public static <T, C, V> Collector<T, ?, IntObj2ObjTable<C, V>> toIntObj2ObjTable(ToIntFunction<? super T> rowMapper,
            Function<? super T, ? extends C> columnMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(IntObj2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsInt(t),
                        columnMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongInt2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongInt2IntHashTable}
     */
    public static <T> Collector<T, ?, LongInt2IntTable> toLongInt2IntTable(ToLongFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(LongInt2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongInt2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongInt2LongHashTable}
     */
    public static <T> Collector<T, ?, LongInt2LongTable> toLongInt2LongTable(ToLongFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(LongInt2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongInt2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongInt2ObjHashTable}
     */
    public static <T, V> Collector<T, ?, LongInt2ObjTable<V>> toLongInt2ObjTable(ToLongFunction<? super T> rowMapper,
            ToIntFunction<? super T> columnMapper, Function<? super T, ? extends V> valueMapper) {
        return Collector.of(LongInt2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.applyAsInt(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongObj2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongObj2IntHashTable}
     */
    public static <T, C> Collector<T, ?, LongObj2IntTable<C>> toLongObj2IntTable(ToLongFunction<? super T> rowMapper,
            Function<? super T, ? extends C> columnMapper, ToIntFunction<? super T> valueMapper) {
        return Collector.of(LongObj2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.apply(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongObj2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongObj2LongHashTable}
     */
    public static <T, C> Collector<T, ?, LongObj2LongTable<C>> toLongObj2LongTable(ToLongFunction<? super T> rowMapper,
            Function<? super T, ? extends C> columnMapper, ToLongFunction<? super T> valueMapper) {
        return Collector.of(LongObj2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.apply(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link LongObj2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <C> the column type
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link LongObj2ObjHashTable}
     */
    public static <T, C, V> Collector<T, ?, LongObj2ObjTable<C, V>> toLongObj2ObjTable(
            ToLongFunction<? super T> rowMapper, Function<? super T, ? extends C> columnMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(LongObj2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.applyAsLong(t),
                        columnMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjInt2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjInt2IntHashTable}
     */
    public static <T, R> Collector<T, ?, ObjInt2IntTable<R>> toObjInt2IntTable(
            Function<? super T, ? extends R> rowMapper, ToIntFunction<? super T> columnMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(ObjInt2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjInt2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjInt2LongHashTable}
     */
    public static <T, R> Collector<T, ?, ObjInt2LongTable<R>> toObjInt2LongTable(
            Function<? super T, ? extends R> rowMapper, ToIntFunction<? super T> columnMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(ObjInt2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsInt(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjInt2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjInt2ObjHashTable}
     */
    public static <T, R, V> Collector<T, ?, ObjInt2ObjTable<R, V>> toObjInt2ObjTable(
            Function<? super T, ? extends R> rowMapper, ToIntFunction<? super T> columnMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(ObjInt2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsInt(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjLong2IntHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjLong2IntHashTable}
     */
    public static <T, R> Collector<T, ?, ObjLong2IntTable<R>> toObjLong2IntTable(
            Function<? super T, ? extends R> rowMapper, ToLongFunction<? super T> columnMapper,
            ToIntFunction<? super T> valueMapper) {
        return Collector.of(ObjLong2IntHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsInt(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjLong2LongHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjLong2LongHashTable}
     */
    public static <T, R> Collector<T, ?, ObjLong2LongTable<R>> toObjLong2LongTable(
            Function<? super T, ? extends R> rowMapper, ToLongFunction<? super T> columnMapper,
            ToLongFunction<? super T> valueMapper) {
        return Collector.of(ObjLong2LongHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsLong(t), valueMapper.applyAsLong(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjLong2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjLong2ObjHashTable}
     */
    public static <T, R, V> Collector<T, ?, ObjLong2ObjTable<R, V>> toObjLong2ObjTable(
            Function<? super T, ? extends R> rowMapper, ToLongFunction<? super T> columnMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(ObjLong2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.applyAsLong(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    /**
     * Returns a {@code Collector} that collects the input elements into a new {@link ObjObj2ObjHashTable}, with rows,
     * columns and values from the mapping functions.
     *
     * <p>If two elements map to the same cell, an {@link IllegalStateException} is thrown when the collection runs. A {@code null} value throws {@link NullPointerException}.
     *
     * @param <T> the type of the input elements
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @param rowMapper a function that extracts the row from each element
     * @param columnMapper a function that extracts the column from each element
     * @param valueMapper a function that extracts the value from each element
     * @return a collector into a new {@link ObjObj2ObjHashTable}
     */
    public static <T, R, C, V> Collector<T, ?, ObjObj2ObjTable<R, C, V>> toObjObj2ObjTable(
            Function<? super T, ? extends R> rowMapper, Function<? super T, ? extends C> columnMapper,
            Function<? super T, ? extends V> valueMapper) {
        return Collector.of(ObjObj2ObjHashTable::new, (table, t) -> putUnique(table, rowMapper.apply(t),
                        columnMapper.apply(t), valueMapper.apply(t)),
                (a, b) -> {
                    b.forEach((r, c, v) -> putUnique(a, r, c, v));
                    return a;
                });
    }

    private static void putUnique(Int2IntMap map, int key, int value) {
        int size = map.size();
        int old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static void putUnique(Int2LongMap map, int key, long value) {
        int size = map.size();
        long old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static void putUnique(Long2IntMap map, long key, int value) {
        int size = map.size();
        int old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static void putUnique(Long2LongMap map, long key, long value) {
        int size = map.size();
        long old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static <V> void putUnique(Int2ObjMap<V> map, int key, V value) {
        V old = map.putIfAbsent(key, value);
        if (old != null) {
            throw duplicate(key, old, value);
        }
    }

    private static <V> void putUnique(Long2ObjMap<V> map, long key, V value) {
        V old = map.putIfAbsent(key, value);
        if (old != null) {
            throw duplicate(key, old, value);
        }
    }

    private static <K> void putUnique(Obj2IntMap<K> map, K key, int value) {
        int size = map.size();
        int old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static <K> void putUnique(Obj2LongMap<K> map, K key, long value) {
        int size = map.size();
        long old = map.putIfAbsent(key, value);
        if (map.size() == size) {
            throw duplicate(key, old, value);
        }
    }

    private static void putUnique(IntInt2IntTable table, int row, int column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(IntInt2LongTable table, int row, int column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <V> void putUnique(IntInt2ObjTable<V> table, int row, int column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(LongLong2IntTable table, long row, long column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(LongLong2LongTable table, long row, long column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <V> void putUnique(LongLong2ObjTable<V> table, long row, long column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R, C> void putUnique(ObjObj2IntTable<R, C> table, R row, C column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R, C> void putUnique(ObjObj2LongTable<R, C> table, R row, C column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <K, V> void putUnique(Obj2ObjMap<K, V> map, K key, V value) {
        V old = map.putIfAbsent(key, value);
        if (old != null) {
            throw duplicate(key, old, value);
        }
    }

    private static void putUnique(IntLong2IntTable table, int row, long column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(IntLong2LongTable table, int row, long column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <V> void putUnique(IntLong2ObjTable<V> table, int row, long column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C> void putUnique(IntObj2IntTable<C> table, int row, C column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C> void putUnique(IntObj2LongTable<C> table, int row, C column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C, V> void putUnique(IntObj2ObjTable<C, V> table, int row, C column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(LongInt2IntTable table, long row, int column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static void putUnique(LongInt2LongTable table, long row, int column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <V> void putUnique(LongInt2ObjTable<V> table, long row, int column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C> void putUnique(LongObj2IntTable<C> table, long row, C column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C> void putUnique(LongObj2LongTable<C> table, long row, C column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <C, V> void putUnique(LongObj2ObjTable<C, V> table, long row, C column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R> void putUnique(ObjInt2IntTable<R> table, R row, int column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R> void putUnique(ObjInt2LongTable<R> table, R row, int column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R, V> void putUnique(ObjInt2ObjTable<R, V> table, R row, int column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R> void putUnique(ObjLong2IntTable<R> table, R row, long column, int value) {
        int size = table.size();
        int old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R> void putUnique(ObjLong2LongTable<R> table, R row, long column, long value) {
        int size = table.size();
        long old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R, V> void putUnique(ObjLong2ObjTable<R, V> table, R row, long column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static <R, C, V> void putUnique(ObjObj2ObjTable<R, C, V> table, R row, C column, V value) {
        int size = table.size();
        V old = table.put(row, column, value);
        if (table.size() == size) {
            throw duplicate("(" + row + ", " + column + ")", old, value);
        }
    }

    private static IllegalStateException duplicate(Object key, Object old, Object value) {
        return new IllegalStateException("Duplicate key " + key + " (attempted merging values " + old + " and " + value
                        + ")");
    }

}
