/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.EnumUniverse;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link ObjSet} of the constants of one enum, one bit per constant, like {@link java.util.EnumSet}. Iteration runs in
 * ordinal order. An enum of up to 64 constants keeps its bits in one field, as {@link java.util.EnumSet} does, and a
 * larger one in an array. {@link #size()} counts the bits.
 *
 * <p>{@link #contains} returns {@code false} for a constant of another enum, and {@link #add} throws
 * {@link ClassCastException} for one.
 *
 * @param <E> the element type
 */
public final class EnumBitSet<E extends Enum<E>> implements ObjSet<E> {

    private final Class<E> type;
    private final E[] universe;
    // Empty when the universe fits in low
    private final long[] high;

    private long low;

    /**
     * Creates an empty set for the constants of {@code type}.
     *
     * @param type the enum class of the elements
     * @throws IllegalArgumentException if {@code type} is not an enum class
     */
    public EnumBitSet(Class<E> type) {
        this.type = type;
        universe = EnumUniverse.of(type);
        high = new long[universe.length > 64 ? (universe.length + 63) >>> 6 : 0];
    }

    /**
     * Creates a set with the same element type and elements as {@code set}.
     *
     * @param set the set whose elements to copy
     * @throws NullPointerException if {@code set} is {@code null}
     */
    public EnumBitSet(EnumBitSet<E> set) {
        type = set.type;
        universe = set.universe;
        low = set.low;
        high = set.high.clone();
    }

    /**
     * Returns a new set holding every constant of {@code type}.
     *
     * @param type the enum class of the elements
     * @param <E> the element type
     * @return a new, full set
     * @throws IllegalArgumentException if {@code type} is not an enum class
     */
    public static <E extends Enum<E>> EnumBitSet<E> allOf(Class<E> type) {
        EnumBitSet<E> set = new EnumBitSet<>(type);
        int n = set.universe.length;
        if (n <= 64) {
            set.low = -1L >>> -n;
        } else {
            Arrays.fill(set.high, -1L);
            set.high[set.high.length - 1] = -1L >>> -n;
        }
        return set;
    }

    @Override
    public int size() {
        int n = Long.bitCount(low);
        for (long w : high) {
            n += Long.bitCount(w);
        }
        return n;
    }

    @Override
    public boolean contains(E value) {
        if (!EnumUniverse.isConstantOf(value, type)) {
            return false;
        }
        int ordinal = value.ordinal();
        long[] high = this.high;
        return ((high.length == 0 ? low : high[ordinal >>> 6]) & 1L << ordinal) != 0;
    }

    @Override
    public boolean add(E value) {
        if (!EnumUniverse.isConstantOf(value, type)) {
            throw notConstant(value);
        }
        int ordinal = value.ordinal();
        long bit = 1L << ordinal;
        long[] high = this.high;
        long w;
        long next;
        if (high.length == 0) {
            w = low;
            low = next = w | bit;
        } else {
            w = high[ordinal >>> 6];
            high[ordinal >>> 6] = next = w | bit;
        }
        return next != w;
    }

    @Override
    public E addOrGet(E value) {
        add(value);
        return value;
    }

    @Override
    public boolean remove(E value) {
        if (!EnumUniverse.isConstantOf(value, type)) {
            return false;
        }
        int ordinal = value.ordinal();
        long bit = 1L << ordinal;
        long[] high = this.high;
        long w;
        long next;
        if (high.length == 0) {
            w = low;
            low = next = w & ~bit;
        } else {
            w = high[ordinal >>> 6];
            high[ordinal >>> 6] = next = w & ~bit;
        }
        return next != w;
    }

    @Override
    public void clear() {
        low = 0;
        Arrays.fill(high, 0);
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {

            private int next = nextOrdinal(0);
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public E next() {
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                last = next;
                next = nextOrdinal(next + 1);
                return universe[last];
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                EnumBitSet.this.remove(universe[last]);
                last = -1;
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (int i = 0, n = words(); i < n; i++) {
            for (long w = word(i); w != 0; w &= w - 1) {
                action.accept(universe[(i << 6) + Long.numberOfTrailingZeros(w)]);
            }
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (int i = 0, n = words(); i < n; i++) {
            for (long w = word(i); w != 0; w &= w - 1) {
                if (!action.test(universe[(i << 6) + Long.numberOfTrailingZeros(w)])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        boolean removed = false;
        for (int i = 0, n = words(); i < n; i++) {
            long kept = word(i);
            for (long w = kept; w != 0; w &= w - 1) {
                int bit = Long.numberOfTrailingZeros(w);
                if (filter.test(universe[(i << 6) + bit])) {
                    kept &= ~(1L << bit);
                    removed = true;
                }
            }
            if (high.length == 0) {
                low = kept;
            } else {
                high[i] = kept;
            }
        }
        return removed;
    }

    @Override
    public boolean containsAll(ObjCollection<? extends E> values) {
        if (values instanceof EnumBitSet<?> other && other.type == type) {
            if ((other.low & ~low) != 0) {
                return false;
            }
            for (int i = 0; i < high.length; i++) {
                if ((other.high[i] & ~high[i]) != 0) {
                    return false;
                }
            }
            return true;
        }
        return ObjSet.super.containsAll(values);
    }

    @Override
    public Stream<E> stream() {
        return IntStream.range(0, universe.length)
                .filter(i -> (word(i >>> 6) & 1L << i) != 0)
                .mapToObj(i -> universe[i]);
    }

    @Override
    public Set<E> asSet() {
        return new ObjSetView<>(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof EnumBitSet<?> other && other.type == type) {
            return low == other.low && Arrays.equals(high, other.high);
        }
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

    private int words() {
        return Math.max(1, high.length);
    }

    private long word(int i) {
        return high.length == 0 ? low : high[i];
    }

    private ClassCastException notConstant(Object value) {
        return new ClassCastException(value.getClass() + " is not " + type);
    }

    private int nextOrdinal(int from) {
        int word = from >>> 6;
        int n = words();
        if (word >= n) {
            return -1;
        }
        long w = word(word) & -1L << from;
        while (w == 0) {
            if (++word == n) {
                return -1;
            }
            w = word(word);
        }
        return (word << 6) + Long.numberOfTrailingZeros(w);
    }

}
