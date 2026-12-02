/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.util.Spliterator;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Array spliterators and streams for the element types the JDK has none for. {@code byte}, {@code short} and
 * {@code char} stream as {@code int}, {@code boolean} as {@code int} 0 or 1, and {@code float} as {@code double}.
 */
public final class ArraySpliterators {

    private ArraySpliterators() { }

    public static IntStream stream(byte[] array) {
        return stream(array, 0, array.length);
    }

    public static IntStream stream(byte[] array, int from, int to) {
        return StreamSupport.intStream(spliterator(array, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static IntStream stream(short[] array) {
        return stream(array, 0, array.length);
    }

    public static IntStream stream(short[] array, int from, int to) {
        return StreamSupport.intStream(spliterator(array, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static IntStream stream(char[] array) {
        return stream(array, 0, array.length);
    }

    public static IntStream stream(boolean[] array) {
        return stream(array, 0, array.length);
    }

    public static IntStream stream(char[] array, int from, int to) {
        return StreamSupport.intStream(spliterator(array, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static IntStream stream(boolean[] array, int from, int to) {
        return StreamSupport.intStream(spliterator(array, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static DoubleStream stream(float[] array) {
        return stream(array, 0, array.length);
    }

    public static DoubleStream stream(float[] array, int from, int to) {
        return StreamSupport.doubleStream(spliterator(array, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static Spliterator.OfInt spliterator(byte[] array, int from, int to, int characteristics) {
        return new Bytes(array, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    public static Spliterator.OfInt spliterator(short[] array, int from, int to, int characteristics) {
        return new Shorts(array, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    public static Spliterator.OfInt spliterator(char[] array, int from, int to, int characteristics) {
        return new Chars(array, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    public static Spliterator.OfInt spliterator(boolean[] array, int from, int to, int characteristics) {
        return new Booleans(array, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    public static Spliterator.OfDouble spliterator(float[] array, int from, int to, int characteristics) {
        return new Floats(array, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    /**
     * Streams bits {@code from} to {@code to} of a packed {@code boolean} array, see {@link Bits}.
     *
     * @param words the packed array
     * @param from the first bit, inclusive
     * @param to the last bit, exclusive
     */
    public static IntStream streamBits(long[] words, int from, int to) {
        return StreamSupport.intStream(spliteratorBits(words, from, to, Spliterator.ORDERED | Spliterator.IMMUTABLE),
                false);
    }

    public static Spliterator.OfInt spliteratorBits(long[] words, int from, int to, int characteristics) {
        return new PackedBooleans(words, from, to, characteristics | Spliterator.SIZED | Spliterator.SUBSIZED);
    }

    private abstract static class Range {

        final int characteristics;
        final int fence;

        int index;

        Range(int index, int fence, int characteristics) {
            this.index = index;
            this.fence = fence;
            this.characteristics = characteristics;
        }

        public long estimateSize() {
            return fence - index;
        }

        public int characteristics() {
            return characteristics;
        }

        /**
         * Gives the lower half to the caller and keeps the upper half, or returns {@code -1}.
         */
        int splitPoint() {
            int mid = (index + fence) >>> 1;
            if (mid <= index) {
                return -1;
            }
            int lo = index;
            index = mid;
            return lo;
        }

    }

    private static final class Bytes extends Range implements Spliterator.OfInt {

        private final byte[] array;

        Bytes(byte[] array, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.array = array;
        }

        @Override
        public OfInt trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new Bytes(array, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(array[index++]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            byte[] a = array;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(a[i]);
            }
            index = fence;
        }

    }

    private static final class Shorts extends Range implements Spliterator.OfInt {

        private final short[] array;

        Shorts(short[] array, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.array = array;
        }

        @Override
        public OfInt trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new Shorts(array, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(array[index++]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            short[] a = array;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(a[i]);
            }
            index = fence;
        }

    }

    private static final class Chars extends Range implements Spliterator.OfInt {

        private final char[] array;

        Chars(char[] array, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.array = array;
        }

        @Override
        public OfInt trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new Chars(array, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(array[index++]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            char[] a = array;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(a[i]);
            }
            index = fence;
        }

    }

    private static final class Booleans extends Range implements Spliterator.OfInt {

        private final boolean[] array;

        Booleans(boolean[] array, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.array = array;
        }

        @Override
        public OfInt trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new Booleans(array, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(array[index++] ? 1 : 0);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            boolean[] a = array;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(a[i] ? 1 : 0);
            }
            index = fence;
        }

    }

    private static final class PackedBooleans extends Range implements Spliterator.OfInt {

        private final long[] words;

        PackedBooleans(long[] words, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.words = words;
        }

        @Override
        public OfInt trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new PackedBooleans(words, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(Bits.get(words, index++) ? 1 : 0);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            long[] w = words;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(Bits.get(w, i) ? 1 : 0);
            }
            index = fence;
        }

    }

    private static final class Floats extends Range implements Spliterator.OfDouble {

        private final float[] array;

        Floats(float[] array, int index, int fence, int characteristics) {
            super(index, fence, characteristics);
            this.array = array;
        }

        @Override
        public OfDouble trySplit() {
            int lo = splitPoint();
            return lo < 0 ? null : new Floats(array, lo, index, characteristics);
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            if (index >= fence) {
                return false;
            }
            action.accept(array[index++]);
            return true;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            float[] a = array;
            for (int i = index, n = fence; i < n; i++) {
                action.accept(a[i]);
            }
            index = fence;
        }

    }

}
