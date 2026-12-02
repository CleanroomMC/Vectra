/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.objs;

import com.cleanroommc.vectra.api.bimap.objs.Obj2ObjBiMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * {@link Obj2ObjBiMap} over two hash maps, {@link Obj2ObjHashMap} forward and {@link Obj2ObjHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public final class Obj2ObjHashBiMap<K, V> implements Obj2ObjBiMap<K, V> {

    private final Obj2ObjHashMap<K, V> forward;
    private final Obj2ObjHashMap<V, K> backward;

    /**
     * Creates an empty bimap.
     */
    public Obj2ObjHashBiMap() {
        forward = new Obj2ObjHashMap<>();
        backward = new Obj2ObjHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2ObjHashBiMap(int expectedSize) {
        forward = new Obj2ObjHashMap<>(expectedSize);
        backward = new Obj2ObjHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2ObjHashBiMap(Obj2ObjMap<? extends K, ? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public V forcePut(K key, V value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public V get(K key) {
        return forward.get(key);
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public V put(K key, V value) {
        return bind(key, value, false);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        V old = forward.get(key);
        return old != null ? old : bind(key, value, false);
    }

    @Override
    public V remove(K key) {
        V old = forward.remove(key);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        V old = forward.get(key);
        if (old != null) {
            return old;
        }
        V value = mapping.apply(key);
        if (value != null) {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        V old = forward.get(key);
        if (old == null) {
            return null;
        }
        V value = remapping.apply(key, old);
        if (value == null) {
            remove(key);
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        V old = forward.get(key);
        V value = remapping.apply(key, old);
        if (value == null) {
            if (old != null) {
                remove(key);
            }
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        V old = forward.get(key);
        V merged = old == null ? value : remapping.apply(old, value);
        if (merged == null) {
            remove(key);
        } else {
            bind(key, merged, false);
        }
        return merged;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        int before = forward.size();
        for (Obj2ObjCursor<K, V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public Stream<K> keyStream() {
        return forward.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return forward.valueStream();
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        Obj2ObjCursor<K, V> cursor = forward.cursor();
        return new Obj2ObjCursor<K, V>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public K key() {
                return cursor.key();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                Objects.requireNonNull(value);
                V old = cursor.value();
                if (old.equals(value)) {
                    return;
                }
                if (backward.containsKey(value)) {
                    throw duplicate(value);
                }
                backward.remove(old);
                cursor.value(value);
                backward.put(value, cursor.key());
            }

            @Override
            public void remove() {
                V old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
    }

    @Override
    public Obj2ObjBiMap<V, K> inverse() {
        return new Inverse();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    /**
     * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
     * {@code force} is set, which removes that key.
     */
    private V bind(K key, V value, boolean force) {
        Objects.requireNonNull(value);
        // One probe both checks the value is free and binds it
        int size = backward.size();
        K prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev.equals(key)) {
                return forward.get(key);
            }
            if (!force) {
                throw duplicate(value);
            }
            forward.remove(prev);
            backward.put(value, key);
        }
        V old = forward.put(key, value);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Obj2ObjBiMap<V, K> {

        @Override
        public K forcePut(V key, K value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public K get(V key) {
            return backward.get(key);
        }

        @Override
        public K getOrDefault(V key, K fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(V key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(K value) {
            return forward.containsKey(value);
        }

        @Override
        public K put(V key, K value) {
            return bind(key, value, false);
        }

        @Override
        public K putIfAbsent(V key, K value) {
            K old = backward.get(key);
            return old != null ? old : bind(key, value, false);
        }

        @Override
        public K remove(V key) {
            K old = backward.remove(key);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public K computeIfAbsent(V key, Function<? super V, ? extends K> mapping) {
            K old = backward.get(key);
            if (old != null) {
                return old;
            }
            K value = mapping.apply(key);
            if (value != null) {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K computeIfPresent(V key, BiFunction<? super V, ? super K, ? extends K> remapping) {
            K old = backward.get(key);
            if (old == null) {
                return null;
            }
            K value = remapping.apply(key, old);
            if (value == null) {
                remove(key);
            } else {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K compute(V key, BiFunction<? super V, ? super K, ? extends K> remapping) {
            K old = backward.get(key);
            K value = remapping.apply(key, old);
            if (value == null) {
                if (old != null) {
                    remove(key);
                }
            } else {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K merge(V key, K value, BiFunction<? super K, ? super K, ? extends K> remapping) {
            Objects.requireNonNull(value);
            K old = backward.get(key);
            K merged = old == null ? value : remapping.apply(old, value);
            if (merged == null) {
                remove(key);
            } else {
                bind(key, merged, false);
            }
            return merged;
        }

        @Override
        public void forEach(BiConsumer<? super V, ? super K> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(BiPredicate<? super V, ? super K> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(BiPredicate<? super V, ? super K> filter) {
            int before = backward.size();
            for (Obj2ObjCursor<V, K> cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public Stream<V> keyStream() {
            return backward.keyStream();
        }

        @Override
        public Stream<K> valueStream() {
            return backward.valueStream();
        }

        @Override
        public Obj2ObjCursor<V, K> cursor() {
            Obj2ObjCursor<V, K> cursor = backward.cursor();
            return new Obj2ObjCursor<V, K>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public V key() {
                    return cursor.key();
                }

                @Override
                public K value() {
                    return cursor.value();
                }

                @Override
                public void value(K value) {
                    Objects.requireNonNull(value);
                    K old = cursor.value();
                    if (old.equals(value)) {
                        return;
                    }
                    if (forward.containsKey(value)) {
                        throw duplicate(value);
                    }
                    forward.remove(old);
                    cursor.value(value);
                    forward.put(value, cursor.key());
                }

                @Override
                public void remove() {
                    K old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<V, K> asMap() {
            return new Obj2ObjMapView<>(this);
        }

        @Override
        public Obj2ObjBiMap<K, V> inverse() {
            return Obj2ObjHashBiMap.this;
        }

        @Override
        public boolean equals(Object o) {
            return Contracts.equals(this, o);
        }

        @Override
        public int hashCode() {
            return Contracts.hashCode(this);
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

        /**
         * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
         * {@code force} is set, which removes that key.
         */
        private K bind(V key, K value, boolean force) {
            Objects.requireNonNull(value);
            // One probe both checks the value is free and binds it
            int size = forward.size();
            V prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev.equals(key)) {
                    return backward.get(key);
                }
                if (!force) {
                    throw duplicate(value);
                }
                backward.remove(prev);
                forward.put(value, key);
            }
            K old = backward.put(key, value);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

    }

}
