/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.set.doubles.DoubleSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.doubles.DoubleHashSet;
import com.cleanroommc.vectra.view.doubles.DoubleSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableDoubleSet implements DoubleSet, Immutable {

    public static final DoubleSet EMPTY = new ImmutableDoubleSet(new DoubleHashSet());

    private final double[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableDoubleSet(DoubleHashSet set) {
        elements = new double[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains(0);
        set.forEach(this::fill);
    }

    public static DoubleSet of(double[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        DoubleHashSet set = new DoubleHashSet(values.length);
        for (double value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableDoubleSet(set);
    }

    public static DoubleSet copyOf(DoubleCollection values) {
        if (values instanceof ImmutableDoubleSet) {
            return (DoubleSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableDoubleSet(new DoubleHashSet(values));
    }

    public static DoubleSet wrap(DoubleHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableDoubleSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(double value) {
        if (Double.doubleToRawLongBits(value) == 0) {
            return containsZero;
        }
        double[] elements = this.elements;
        int mask = elements.length - 2;
        long bits = Double.doubleToLongBits(value);
        int i = Hashing.mix(bits) & mask;
        double e = elements[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(e) == bits) {
            return true;
        }
        if (Double.doubleToRawLongBits(e) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            e = elements[i];
            if (Double.doubleToRawLongBits(e) == bits) {
                return true;
            }
            if (Double.doubleToRawLongBits(e) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleIterator iterator() {
        return new DoubleIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public double nextDouble() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                double[] elements = ImmutableDoubleSet.this.elements;
                int p = pos - 1;
                if (p == elements.length - 1) {
                    if (containsZero) {
                        pos = p;
                        return 0;
                    }
                    p--;
                }
                while (Double.doubleToRawLongBits(elements[p]) == 0) {
                    p--;
                }
                pos = p;
                return elements[p];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(DoubleConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        double[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            double e = elements[i];
            if (Double.doubleToRawLongBits(e) != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double[] toDoubleArray() {
        double[] array = new double[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(elements, containsZero ? elements.length - 1 : -1,
                        size, elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Double> asSet() {
        return new DoubleSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof DoubleSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (double e : elements) {
            h += Double.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(double value) {
        int mask = elements.length - 2;
        if (Double.doubleToRawLongBits(value) == 0) {
            return;
        }
        int i = Hashing.mix(value) & mask;
        while (Double.doubleToRawLongBits(elements[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        elements[i] = Double.longBitsToDouble(Double.doubleToLongBits(value));
    }

}
