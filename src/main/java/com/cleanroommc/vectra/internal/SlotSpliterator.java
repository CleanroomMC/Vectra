/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.lang.reflect.Array;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.LongConsumer;

/**
 * Splits a hash table by slot range and reads one parallel array. A slot is occupied when its entry in the occupancy
 * array is non-zero or non-null, or when it is the zero-key slot. Only the unsplit spliterator knows its exact size.
 *
 * <p>The occupancy array is any primitive array or an {@code Object[]}. A {@code float} or {@code double} entry counts
 * as occupied when its bits are non-zero, so {@code -0.0} is a key. {@code byte}, {@code short} and {@code char}
 * sources stream as {@code int}, {@code boolean} sources as {@code int} 0 or 1, and {@code float} sources as
 * {@code double}. {@code boolean} sources are packed into {@code long} words, see {@link Bits}.
 *
 * <p>A {@link Bitmap} occupancy marks slot {@code i} occupied when bit {@code i} is set, with no zero slot.
 *
 * <p>Each element type traverses in its own loop, so the consumer call site stays specific to that type.
 */
public abstract class SlotSpliterator<T, S extends SlotSpliterator<T, S>> implements Spliterator<T> {

    private static final int BYTE = 0;
    private static final int SHORT = 1;
    private static final int CHAR = 2;
    private static final int INT = 3;
    private static final int LONG = 4;
    private static final int FLOAT = 5;
    private static final int DOUBLE = 6;
    private static final int OBJ = 7;
    private static final int BOOLEAN = 8;
    private static final int BITMAP = 9;

    final Object occupancy;
    final int kind;
    final int zeroSlot;
    final int characteristics;
    final int fence;

    int index;
    private long estimate;
    private boolean exact;

    SlotSpliterator(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
            int characteristics) {
        this.occupancy = occupancy;
        this.kind = kind;
        this.zeroSlot = zeroSlot;
        this.index = index;
        this.fence = fence;
        this.estimate = estimate;
        this.exact = exact;
        this.characteristics = characteristics;
    }

    /**
     * Streams {@code source} over a table whose occupancy is marked by non-zero {@code occupancy} entries.
     *
     * @param occupancy the keys of a primitive-keyed table, or the cached hashes or keys of an object-keyed one
     * @param zeroSlot the slot holding the zero key, or {@code -1} if absent
     * @param size the number of entries
     * @param source the array to read
     * @param characteristics the characteristics besides {@code SIZED}
     */
    public static Spliterator.OfInt ofInt(Object occupancy, int zeroSlot, int size, int[] source, int characteristics) {
        return new Ints(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfLong ofLong(Object occupancy, int zeroSlot, int size, long[] source,
            int characteristics) {
        return new Longs(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfDouble ofDouble(Object occupancy, int zeroSlot, int size, double[] source,
            int characteristics) {
        return new Doubles(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfInt ofByte(Object occupancy, int zeroSlot, int size, byte[] source,
            int characteristics) {
        return new Bytes(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfInt ofShort(Object occupancy, int zeroSlot, int size, short[] source,
            int characteristics) {
        return new Shorts(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfInt ofChar(Object occupancy, int zeroSlot, int size, char[] source,
            int characteristics) {
        return new Chars(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfInt ofBoolean(Object occupancy, int zeroSlot, int size, long[] source,
            int characteristics) {
        return new Booleans(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static Spliterator.OfDouble ofFloat(Object occupancy, int zeroSlot, int size, float[] source,
            int characteristics) {
        return new Floats(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    public static <T> Spliterator<T> ofObj(Object occupancy, int zeroSlot, int size, Object[] source,
            int characteristics) {
        return new Objs<>(occupancy, kindOf(occupancy), zeroSlot, 0, length(occupancy), size, true, characteristics,
                source);
    }

    private static int kindOf(Object occupancy) {
        return switch (occupancy) {
            case byte[] _ -> BYTE;
            case short[] _ -> SHORT;
            case char[] _ -> CHAR;
            case boolean[] _ -> BOOLEAN;
            case int[] _ -> INT;
            case long[] _ -> LONG;
            case float[] _ -> FLOAT;
            case double[] _ -> DOUBLE;
            case Object[] _ -> OBJ;
            case Bitmap _ -> BITMAP;
            default -> throw new IllegalArgumentException();
        };
    }

    private static int length(Object occupancy) {
        return occupancy instanceof Bitmap bitmap ? bitmap.words().length << 6 : Array.getLength(occupancy);
    }

    @Override
    public S trySplit() {
        int mid = (index + fence) >>> 1;
        if (mid <= index) {
            return null;
        }
        int from = index;
        index = mid;
        estimate >>>= 1;
        exact = false;
        return split(from, mid, estimate);
    }

    @Override
    public long estimateSize() {
        return estimate;
    }

    @Override
    public int characteristics() {
        return exact ? characteristics | SIZED : characteristics;
    }

    abstract S split(int from, int to, long estimate);

    /**
     * Returns the next occupied slot below the fence, or {@code -1}.
     */
    final int advance() {
        for (int i = index; i < fence; i++) {
            if (i == zeroSlot || occupied(i)) {
                index = i + 1;
                return i;
            }
        }
        index = fence;
        return -1;
    }

    /**
     * Claims the remaining range and returns the zero slot if it falls inside it, or {@code -1}. The zero slot's
     * occupancy entry is always 0, so the bulk loops skip it on their own.
     */
    final int claimRemaining() {
        int from = index;
        index = fence;
        return zeroSlot >= from && zeroSlot < fence ? zeroSlot : -1;
    }

    final boolean occupied(int i) {
        return switch (kind) {
            case BYTE -> ((byte[]) occupancy)[i] != 0;
            case SHORT -> ((short[]) occupancy)[i] != 0;
            case CHAR -> ((char[]) occupancy)[i] != 0;
            case BOOLEAN -> ((boolean[]) occupancy)[i];
            case INT -> ((int[]) occupancy)[i] != 0;
            case LONG -> ((long[]) occupancy)[i] != 0;
            case FLOAT -> Float.floatToRawIntBits(((float[]) occupancy)[i]) != 0;
            case DOUBLE -> Double.doubleToRawLongBits(((double[]) occupancy)[i]) != 0;
            case BITMAP -> Bits.get(((Bitmap) occupancy).words(), i);
            default -> ((Object[]) occupancy)[i] != null;
        };
    }

    private static final class Ints extends SlotSpliterator<Integer, Ints> implements Spliterator.OfInt {

        private final int[] source;

        Ints(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, int[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            int[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Ints split(int from, int to, long estimate) {
            return new Ints(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Longs extends SlotSpliterator<Long, Longs> implements Spliterator.OfLong {

        private final long[] source;

        Longs(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, long[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            long[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Longs split(int from, int to, long estimate) {
            return new Longs(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Doubles extends SlotSpliterator<Double, Doubles> implements Spliterator.OfDouble {

        private final double[] source;

        Doubles(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, double[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            double[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Doubles split(int from, int to, long estimate) {
            return new Doubles(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Bytes extends SlotSpliterator<Integer, Bytes> implements Spliterator.OfInt {

        private final byte[] source;

        Bytes(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, byte[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            byte[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Bytes split(int from, int to, long estimate) {
            return new Bytes(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Shorts extends SlotSpliterator<Integer, Shorts> implements Spliterator.OfInt {

        private final short[] source;

        Shorts(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, short[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            short[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Shorts split(int from, int to, long estimate) {
            return new Shorts(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Chars extends SlotSpliterator<Integer, Chars> implements Spliterator.OfInt {

        private final char[] source;

        Chars(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, char[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            char[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Chars split(int from, int to, long estimate) {
            return new Chars(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Booleans extends SlotSpliterator<Integer, Booleans> implements Spliterator.OfInt {

        private final long[] source;

        Booleans(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, long[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(Bits.get(source, slot) ? 1 : 0);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            long[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(Bits.get(source, zero) ? 1 : 0);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(Bits.get(source, i) ? 1 : 0);
                }
            }
        }

        @Override
        Booleans split(int from, int to, long estimate) {
            return new Booleans(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    private static final class Floats extends SlotSpliterator<Double, Floats> implements Spliterator.OfDouble {

        private final float[] source;

        Floats(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, float[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept(source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            float[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept(source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept(source[i]);
                }
            }
        }

        @Override
        Floats split(int from, int to, long estimate) {
            return new Floats(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    @SuppressWarnings("unchecked")
    private static final class Objs<T> extends SlotSpliterator<T, Objs<T>> {

        private final Object[] source;

        Objs(Object occupancy, int kind, int zeroSlot, int index, int fence, long estimate, boolean exact,
                int characteristics, Object[] source) {
            super(occupancy, kind, zeroSlot, index, fence, estimate, exact, characteristics);
            this.source = source;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            int slot = advance();
            if (slot < 0) {
                return false;
            }
            action.accept((T) source[slot]);
            return true;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Object[] source = this.source;
            int from = index;
            int to = fence;
            int zero = claimRemaining();
            if (zero >= 0) {
                action.accept((T) source[zero]);
            }
            for (int i = from; i < to; i++) {
                if (occupied(i)) {
                    action.accept((T) source[i]);
                }
            }
        }

        @Override
        Objs<T> split(int from, int to, long estimate) {
            return new Objs<>(occupancy, kind, zeroSlot, from, to, estimate, false, characteristics, source);
        }

    }

    /**
     * Occupancy as a packed bit set, see {@link Bits}.
     *
     * @param words the bit words
     */
    public record Bitmap(long[] words) { }

}
