/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.memoize;

import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2LongHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2ObjHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2IntHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2LongHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2IntHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2LongHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ObjHashMap;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongFunction;
import java.util.function.LongSupplier;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/**
 * Factories for memoized suppliers and functions.
 *
 * <p>Memoized functions cache every result in a concurrent hash map and never evict. Under contention the source
 * function may run more than once for the same key, and only one result is kept, so it should be free of side
 * effects. Functions that return objects must not return {@code null}.
 */
public final class Memoize {

    private Memoize() { }

    /**
     * Returns a supplier that computes {@code source} once and caches the value.
     *
     * @param source the supplier to cache
     * @param <T> the value type
     * @return the memoized supplier
     */
    public static <T> MemoizedSupplier<T> supplier(Supplier<? extends T> source) {
        return new MemoizedSupplier<>(Objects.requireNonNull(source), 0);
    }

    /**
     * Returns a supplier that caches the value of {@code source} for {@code lifetime}, then computes it again.
     *
     * @param source the supplier to cache
     * @param lifetime how long a value stays cached
     * @param <T> the value type
     * @return the memoized supplier
     * @throws IllegalArgumentException if {@code lifetime} is not positive
     */
    public static <T> MemoizedSupplier<T> supplier(Supplier<? extends T> source, Duration lifetime) {
        return new MemoizedSupplier<>(Objects.requireNonNull(source), nanos(lifetime));
    }

    /**
     * Returns a supplier that computes {@code source} once and caches the value.
     *
     * @param source the supplier to cache
     * @return the memoized supplier
     */
    public static MemoizedIntSupplier intSupplier(IntSupplier source) {
        return new MemoizedIntSupplier(Objects.requireNonNull(source), 0);
    }

    /**
     * Returns a supplier that caches the value of {@code source} for {@code lifetime}, then computes it again.
     *
     * @param source the supplier to cache
     * @param lifetime how long a value stays cached
     * @return the memoized supplier
     * @throws IllegalArgumentException if {@code lifetime} is not positive
     */
    public static MemoizedIntSupplier intSupplier(IntSupplier source, Duration lifetime) {
        return new MemoizedIntSupplier(Objects.requireNonNull(source), nanos(lifetime));
    }

    /**
     * Returns a supplier that computes {@code source} once and caches the value.
     *
     * @param source the supplier to cache
     * @return the memoized supplier
     */
    public static MemoizedLongSupplier longSupplier(LongSupplier source) {
        return new MemoizedLongSupplier(Objects.requireNonNull(source), 0);
    }

    /**
     * Returns a supplier that caches the value of {@code source} for {@code lifetime}, then computes it again.
     *
     * @param source the supplier to cache
     * @param lifetime how long a value stays cached
     * @return the memoized supplier
     * @throws IllegalArgumentException if {@code lifetime} is not positive
     */
    public static MemoizedLongSupplier longSupplier(LongSupplier source, Duration lifetime) {
        return new MemoizedLongSupplier(Objects.requireNonNull(source), nanos(lifetime));
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @return the memoized function
     */
    public static IntUnaryOperator intUnaryOperator(IntUnaryOperator source) {
        Objects.requireNonNull(source);
        ConcurrentInt2IntHashMap cache = new ConcurrentInt2IntHashMap();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @return the memoized function
     */
    public static IntToLongFunction intToLongFunction(IntToLongFunction source) {
        Objects.requireNonNull(source);
        ConcurrentInt2LongHashMap cache = new ConcurrentInt2LongHashMap();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @param <V> the result type
     * @return the memoized function
     */
    public static <V> IntFunction<V> intFunction(IntFunction<? extends V> source) {
        Objects.requireNonNull(source);
        ConcurrentInt2ObjHashMap<V> cache = new ConcurrentInt2ObjHashMap<>();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @return the memoized function
     */
    public static LongToIntFunction longToIntFunction(LongToIntFunction source) {
        Objects.requireNonNull(source);
        ConcurrentLong2IntHashMap cache = new ConcurrentLong2IntHashMap();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @return the memoized function
     */
    public static LongUnaryOperator longUnaryOperator(LongUnaryOperator source) {
        Objects.requireNonNull(source);
        ConcurrentLong2LongHashMap cache = new ConcurrentLong2LongHashMap();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @param <V> the result type
     * @return the memoized function
     */
    public static <V> LongFunction<V> longFunction(LongFunction<? extends V> source) {
        Objects.requireNonNull(source);
        ConcurrentLong2ObjHashMap<V> cache = new ConcurrentLong2ObjHashMap<>();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @param <K> the key type
     * @return the memoized function
     */
    public static <K> ToIntFunction<K> toIntFunction(ToIntFunction<? super K> source) {
        Objects.requireNonNull(source);
        ConcurrentObj2IntHashMap<K> cache = new ConcurrentObj2IntHashMap<>();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @param <K> the key type
     * @return the memoized function
     */
    public static <K> ToLongFunction<K> toLongFunction(ToLongFunction<? super K> source) {
        Objects.requireNonNull(source);
        ConcurrentObj2LongHashMap<K> cache = new ConcurrentObj2LongHashMap<>();
        return key -> cache.computeIfAbsent(key, source);
    }

    /**
     * Returns a function that caches each result of {@code source}.
     *
     * @param source the function to cache
     * @param <K> the key type
     * @param <V> the result type
     * @return the memoized function
     */
    public static <K, V> Function<K, V> function(Function<? super K, ? extends V> source) {
        Objects.requireNonNull(source);
        ConcurrentObj2ObjHashMap<K, V> cache = new ConcurrentObj2ObjHashMap<>();
        return key -> cache.computeIfAbsent(key, source);
    }

    private static long nanos(Duration lifetime) {
        if (lifetime.isNegative() || lifetime.isZero()) {
            throw new IllegalArgumentException("Lifetime must be positive: " + lifetime);
        }
        return lifetime.toNanos();
    }

}
