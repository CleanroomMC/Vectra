/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteFunction;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2ByteMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Byte2ObjBiMap} over two hash maps, {@link Byte2ObjHashMap} forward and {@link Obj2ByteHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
public final class Byte2ObjHashBiMap<V> implements Byte2ObjBiMap<V> {

    private final Byte2ObjHashMap<V> forward;
    private final Obj2ByteHashMap<V> backward;

    /**
     * Creates an empty bimap.
     */
    public Byte2ObjHashBiMap() {
        forward = new Byte2ObjHashMap<>();
        backward = new Obj2ByteHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2ObjHashBiMap(int expectedSize) {
        forward = new Byte2ObjHashMap<>(expectedSize);
        backward = new Obj2ByteHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ObjHashBiMap(Byte2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public V forcePut(byte key, V value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public V get(byte key) {
        return forward.get(key);
    }

    @Override
    public V getOrDefault(byte key, V fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(byte key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public V put(byte key, V value) {
        return bind(key, value, false);
    }

    @Override
    public V putIfAbsent(byte key, V value) {
        V old = forward.get(key);
        return old != null ? old : bind(key, value, false);
    }

    @Override
    public V remove(byte key) {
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
    public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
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
    public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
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
    public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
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
    public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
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
    public void forEach(ByteObjConsumer<? super V> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
        int before = forward.size();
        for (Byte2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public IntStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return forward.valueStream();
    }

    @Override
    public Byte2ObjCursor<V> cursor() {
        Byte2ObjCursor<V> cursor = forward.cursor();
        return new Byte2ObjCursor<V>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public byte key() {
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
    public Map<Byte, V> asMap() {
        return new Byte2ObjMapView<>(this);
    }

    @Override
    public Obj2ByteBiMap<V> inverse() {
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
    private V bind(byte key, V value, boolean force) {
        Objects.requireNonNull(value);
        // One probe both checks the value is free and binds it
        int size = backward.size();
        byte prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev == key) {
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
    private final class Inverse implements Obj2ByteBiMap<V> {

        @Override
        public byte forcePut(V key, byte value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public byte get(V key) {
            return backward.get(key);
        }

        @Override
        public byte getOrDefault(V key, byte fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(V key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(V key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(byte value) {
            return forward.containsKey(value);
        }

        @Override
        public byte put(V key, byte value) {
            return bind(key, value, false);
        }

        @Override
        public byte putIfAbsent(V key, byte value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public byte remove(V key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public byte addAndGet(V key, byte delta) {
            byte value = (byte) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndAdd(V key, byte delta) {
            byte old = backward.get(key);
            bind(key, (byte) (old + delta), false);
            return old;
        }

        @Override
        public byte updateAndGet(V key, ByteUnaryOperator update) {
            byte value = update.applyAsByte(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndUpdate(V key, ByteUnaryOperator update) {
            byte old = backward.get(key);
            bind(key, update.applyAsByte(old), false);
            return old;
        }

        @Override
        public byte computeIfAbsent(V key, ToByteFunction<? super V> mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            byte value = mapping.applyAsByte(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte computeIfPresent(V key, ObjByteToByteFunction<? super V> remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte value = remapping.applyAsByte(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte merge(V key, byte value, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            byte merged = remapping.applyAsByte(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ObjByteConsumer<? super V> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ObjBytePredicate<? super V> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ObjBytePredicate<? super V> filter) {
            int before = backward.size();
            for (Obj2ByteCursor<V> cursor = cursor(); cursor.hasNext();) {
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
        public IntStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Obj2ByteCursor<V> cursor() {
            Obj2ByteCursor<V> cursor = backward.cursor();
            return new Obj2ByteCursor<V>() {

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
                public byte value() {
                    return cursor.value();
                }

                @Override
                public void value(byte value) {
                    byte old = cursor.value();
                    if (old == value) {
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
                    byte old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<V, Byte> asMap() {
            return new Obj2ByteMapView<>(this);
        }

        @Override
        public Byte2ObjBiMap<V> inverse() {
            return Byte2ObjHashBiMap.this;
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
        private byte bind(V key, byte value, boolean force) {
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
            size = backward.size();
            byte old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
