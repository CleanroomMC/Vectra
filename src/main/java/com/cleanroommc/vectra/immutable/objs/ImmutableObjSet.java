/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.EnumBitSet;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.set.refs.RefHashSet;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObjSet<E> implements ObjSet<E>, Immutable {

    private static final ObjSet<?> EMPTY = new ImmutableObjSet<>(new ObjHashSet<>());

    private final Object[] keys;
    private final int[] hashes;
    private final int size;

    private ImmutableObjSet(ObjCollection<? extends E> source) {
        int capacity = Linear.frozenCapacityFor(source.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        size = source.size();
        source.forEach(this::fill);
    }

    public static <E> ObjSet<E> of() {
        return (ObjSet<E>) EMPTY;
    }

    public static <E> ObjSet<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjSet || source instanceof ImmutableKeyedObjSet) {
            return (ObjSet<E>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObjSet.ByIdentity<>(new RefHashSet<>(source));
        }
        if (source instanceof EnumBitSet<?> enums) {
            return new ImmutableKeyedObjSet<>((ObjSet<E>) new EnumBitSet<>(enums));
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObjSet<>(new ObjHashSet<>(source));
    }

    public static <E> ObjSet<E> wrap(ObjSet<E> target) {
        if (target instanceof ImmutableObjSet<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjSet<>(target);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        int hash = Hashing.tag(value.hashCode());
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == hash && value.equals(keys[i])) {
                return true;
            }
            if (h == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public E addOrGet(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ObjCollection<? extends E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {

            private int pos = keys.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public E next() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                int[] hashes = ImmutableObjSet.this.hashes;
                int p = pos - 1;
                while (hashes[p] == 0) {
                    p--;
                }
                pos = p;
                return (E) keys[p];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] keys = this.keys;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((E) k)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(ObjCollection<E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(ObjCollection<E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<E> stream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<E> asSet() {
        return new ObjSetView<>(this);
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

    private void fill(Object key) {
        int hash = Hashing.tag(key.hashCode());
        int mask = hashes.length - 1;
        int i = hash & mask;
        while (hashes[i] != 0) {
            i = (i + 1) & mask;
        }
        hashes[i] = hash;
        keys[i] = key;
    }

}
