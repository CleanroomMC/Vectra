/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.floats.FloatHashSet;
import com.cleanroommc.vectra.view.floats.FloatSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableFloatSet implements FloatSet, Immutable {

    public static final FloatSet EMPTY = new ImmutableFloatSet(new FloatHashSet());

    private final float[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableFloatSet(FloatHashSet set) {
        elements = new float[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains(0);
        set.forEach(this::fill);
    }

    public static FloatSet of(float[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        FloatHashSet set = new FloatHashSet(values.length);
        for (float value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableFloatSet(set);
    }

    public static FloatSet copyOf(FloatCollection values) {
        if (values instanceof ImmutableFloatSet) {
            return (FloatSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableFloatSet(new FloatHashSet(values));
    }

    public static FloatSet wrap(FloatHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableFloatSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(float value) {
        if (Float.floatToRawIntBits(value) == 0) {
            return containsZero;
        }
        float[] elements = this.elements;
        int mask = elements.length - 2;
        int bits = Float.floatToIntBits(value);
        int i = Hashing.mix(bits) & mask;
        float e = elements[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(e) == bits) {
            return true;
        }
        if (Float.floatToRawIntBits(e) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            e = elements[i];
            if (Float.floatToRawIntBits(e) == bits) {
                return true;
            }
            if (Float.floatToRawIntBits(e) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(float... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public FloatIterator iterator() {
        return new FloatIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public float nextFloat() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                float[] elements = ImmutableFloatSet.this.elements;
                int p = pos - 1;
                if (p == elements.length - 1) {
                    if (containsZero) {
                        pos = p;
                        return 0;
                    }
                    p--;
                }
                while (Float.floatToRawIntBits(elements[p]) == 0) {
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
    public void forEach(FloatConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        float[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            float e = elements[i];
            if (Float.floatToRawIntBits(e) != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float[] toFloatArray() {
        float[] array = new float[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(elements, containsZero ? elements.length - 1 : -1,
                        size, elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Float> asSet() {
        return new FloatSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof FloatSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (float e : elements) {
            h += Float.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(float value) {
        int mask = elements.length - 2;
        if (Float.floatToRawIntBits(value) == 0) {
            return;
        }
        int i = Hashing.mix(value) & mask;
        while (Float.floatToRawIntBits(elements[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        elements[i] = Float.intBitsToFloat(Float.floatToIntBits(value));
    }

}
