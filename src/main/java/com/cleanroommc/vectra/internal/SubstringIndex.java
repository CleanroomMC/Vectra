/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.set.objs.ObjHashSet;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Substring search over every 1, 2 and 3-character gram of the keys.
 *
 * <p>Characters map to symbols of up to 6 bits, the most frequent characters first. When the keys hold more distinct
 * characters than there are symbols, the rarest share one symbol.
 *
 * <p>The keys are sorted by the Gray code of the set of symbols each holds, most frequent symbol first. Keys that share
 * a symbol then sit in long runs. A 1-character query walks the symbol's long runs over the key array, and reads the
 * keys of its short runs from a posting list.
 *
 * <p>Posting lists hold key ids as 16-bit offsets within blocks of 65,536 keys, and the keys themselves sit in one array
 * per block. Every list sits in one {@code char[]}, addressed block by block. A gram's symbols pack into a code, and a
 * bitmap with rank counts numbers the codes that occur, so a lookup needs no hashing.
 *
 * <p>A query of up to 3 characters reads one gram's runs and list. Its matches need no check unless the query holds a
 * shared symbol. A longer query takes the lists of its trigrams, shortest first, and intersects them until few
 * candidates remain. Each candidate is then checked with {@link String#contains}.
 */
public final class SubstringIndex extends KeyIndex {

    private static final int MAX_BITS = 6;
    private static final int BLOCK_BITS = 16;
    private static final int BLOCK_MASK = (1 << BLOCK_BITS) - 1;

    /**
     * Below this length, walking a run costs more than reading its keys from a posting list.
     */
    private static final int RUN_MIN = 32;

    /**
     * Below this many candidates, checking each with {@code contains} costs less than another intersection.
     */
    private static final int CHECK_BELOW = 32;

    private String[][] keys = new String[0][];
    private int size;
    private byte[] symbols = new byte[0];
    private int bits = 1;
    private int shared = -1;
    private int[] runOffsets;
    private int[] runs;
    private long[] present;
    private int[] ranks;
    private int grams;
    private int[] offsets;
    private char[] postings;

    public SubstringIndex(Predicate<String> live) {
        super(live);
    }

    public SubstringIndex(ObjHashSet<String> owner) {
        super(owner);
    }

    /**
     * Keeps the first {@code count} entries of {@code candidates} that also sit in {@code list[from, to)}, and returns
     * how many remain. A list much longer than the candidates is searched by galloping instead of a linear merge.
     */
    private static int intersect(char[] candidates, int count, char[] list, int from, int to) {
        int kept = 0;
        if (to - from > count << 3) {
            for (int i = 0; i < count && from < to; i++) {
                char id = candidates[i];
                from = gallop(list, from, to, id);
                if (from < to && list[from] == id) {
                    candidates[kept++] = id;
                    from++;
                }
            }
            return kept;
        }
        int i = 0;
        while (i < count && from < to) {
            char a = candidates[i];
            char b = list[from];
            if (a < b) {
                i++;
            } else if (a > b) {
                from++;
            } else {
                candidates[kept++] = a;
                i++;
                from++;
            }
        }
        return kept;
    }

    /**
     * Returns the first index in {@code list[from, to)} whose entry is not below {@code id}, or {@code to}.
     */
    private static int gallop(char[] list, int from, int to, char id) {
        if (from >= to || list[from] >= id) {
            return from;
        }
        int lo = from;
        int step = 1;
        while (lo + step < to && list[lo + step] < id) {
            lo += step;
            step <<= 1;
        }
        int hi = Math.min(lo + step, to);
        lo++;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (list[mid] < id) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    @Override
    int bakedSize() {
        return size;
    }

    @Override
    boolean isBaked(String key) {
        return !forEachBaked(key, match -> !match.equals(key));
    }

    @Override
    boolean matches(String key, String query) {
        return key.contains(query);
    }

    @Override
    void rebuild(String[] keys, int size) {
        int[] frequency = new int[Character.MAX_VALUE + 1];
        int longest = 0;
        long characters = 0;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            int length = key.length();
            for (int j = 0; j < length; j++) {
                frequency[key.charAt(j)]++;
            }
            longest = Math.max(longest, length);
            characters += length;
        }
        int distinct = 0;
        for (int count : frequency) {
            if (count != 0) {
                distinct++;
            }
        }

        // Widen the symbols until every character has its own, but keep the trigram table no larger than the text.
        int bits = 1;
        while (bits < MAX_BITS && 1 << bits < distinct && 1L << 3 * bits < Math.max(1 << 12, characters)) {
            bits++;
        }
        int shared = distinct > 1 << bits ? (1 << bits) - 1 : -1;
        int own = shared < 0 ? distinct : shared;
        long[] ranked = new long[distinct];
        for (int c = 0, n = 0; c < frequency.length; c++) {
            if (frequency[c] != 0) {
                ranked[n++] = (long) frequency[c] << 16 | c;
            }
        }
        Arrays.sort(ranked);
        int highest = 0;
        for (int r = 0; r < own; r++) {
            highest = Math.max(highest, (int) (ranked[distinct - 1 - r] & 0xFFFF));
        }
        byte[] symbols = new byte[own == 0 ? 0 : highest + 1];
        Arrays.fill(symbols, (byte) shared);
        for (int r = 0; r < own; r++) {
            symbols[(int) (ranked[distinct - 1 - r] & 0xFFFF)] = (byte) r;
        }
        this.symbols = symbols;
        this.bits = bits;
        this.shared = shared;

        // Sort by the Gray code of each key's symbol set, the most frequent symbol as the top bit. Neighbours then differ
        // in few symbols. The low bits make room for the key's position and only order the rarest symbols.
        long[] masks = new long[size];
        long[] order = new long[size];
        long position = (1L << 32 - Integer.numberOfLeadingZeros(size)) - 1;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            long mask = 0;
            for (int j = 0; j < key.length(); j++) {
                mask |= Long.MIN_VALUE >>> symbol(key.charAt(j));
            }
            masks[i] = mask;
            mask ^= mask >>> 1;
            mask ^= mask >>> 2;
            mask ^= mask >>> 4;
            mask ^= mask >>> 8;
            mask ^= mask >>> 16;
            mask ^= mask >>> 32;
            order[i] = (mask & ~position ^ Long.MIN_VALUE) | i;
        }
        Arrays.sort(order);
        int blocks = size + BLOCK_MASK >>> BLOCK_BITS;
        String[][] ordered = new String[blocks][];
        for (int b = 0; b < blocks; b++) {
            ordered[b] = new String[Math.min(size - (b << BLOCK_BITS), 1 << BLOCK_BITS)];
        }
        for (int i = 0; i < size; i++) {
            int at = (int) (order[i] & position);
            ordered[i >>> BLOCK_BITS][i & BLOCK_MASK] = keys[at];
            order[i] = masks[at];
        }

        // Collect every run as its symbol, start and end.
        int[] ended = new int[64];
        int count = 0;
        int[] starts = new int[1 << bits];
        for (int i = 0; i <= size; i++) {
            long before = i > 0 ? order[i - 1] : 0;
            long after = i < size ? order[i] : 0;
            for (long changed = before ^ after; changed != 0; changed &= changed - 1) {
                int symbol = 63 - Long.numberOfTrailingZeros(changed);
                if ((after & changed & -changed) != 0) {
                    starts[symbol] = i;
                    continue;
                }
                if (count + 3 > ended.length) {
                    ended = Arrays.copyOf(ended, ended.length << 1);
                }
                ended[count++] = symbol;
                ended[count++] = starts[symbol];
                ended[count++] = i;
            }
        }

        int singles = 1 << bits;
        int pairs = singles + (1 << 2 * bits);
        int codes = pairs + (1 << 3 * bits);
        int[] counts = new int[blocks * codes];
        int[] runOffsets = new int[singles + 1];
        for (int r = 0; r < count; r += 3) {
            int symbol = ended[r];
            if (ended[r + 2] - ended[r + 1] >= RUN_MIN) {
                runOffsets[symbol + 1] += 2;
            } else {
                for (int i = ended[r + 1]; i < ended[r + 2]; i++) {
                    counts[(i >>> BLOCK_BITS) * codes + symbol]++;
                }
            }
        }
        for (int s = 1; s <= singles; s++) {
            runOffsets[s] += runOffsets[s - 1];
        }

        int[] last = new int[codes];
        byte[] buffer = new byte[longest];
        for (int id = 0; id < size; id++) {
            int length = encode(ordered[id >>> BLOCK_BITS][id & BLOCK_MASK], buffer);
            int stamp = id + 1;
            int block = (id >>> BLOCK_BITS) * codes;
            for (int j = 0; j + 1 < length; j++) {
                int pair = buffer[j] << bits | buffer[j + 1];
                if (last[singles + pair] != stamp) {
                    last[singles + pair] = stamp;
                    counts[block + singles + pair]++;
                }
                if (j + 2 < length) {
                    int code = pairs + (pair << bits | buffer[j + 2]);
                    if (last[code] != stamp) {
                        last[code] = stamp;
                        counts[block + code]++;
                    }
                }
            }
        }
        long[] present = new long[(codes >>> 6) + 1];
        for (int b = 0; b < blocks; b++) {
            for (int code = 0, at = b * codes; code < codes; code++,at++) {
                if (counts[at] != 0) {
                    present[code >>> 6] |= 1L << code;
                }
            }
        }
        int[] ranks = new int[present.length];
        int grams = 0;
        for (int w = 0; w < present.length; w++) {
            ranks[w] = grams;
            grams += Long.bitCount(present[w]);
        }

        // Each count becomes its list's write position, so the fill passes need no rank lookups.
        int[] offsets = new int[blocks * grams + 1];
        int total = 0;
        for (int b = 0, at = 0; b < blocks; b++) {
            for (int w = 0; w < present.length; w++) {
                for (long word = present[w]; word != 0; word &= word - 1) {
                    int code = b * codes + (w << 6 | Long.numberOfTrailingZeros(word));
                    offsets[at++] = total;
                    total += counts[code];
                    counts[code] = offsets[at - 1];
                }
            }
        }
        offsets[blocks * grams] = total;
        char[] postings = new char[total];

        int[] runs = new int[runOffsets[singles]];
        int[] next = Arrays.copyOf(runOffsets, singles);
        for (int r = 0; r < count; r += 3) {
            int symbol = ended[r];
            if (ended[r + 2] - ended[r + 1] >= RUN_MIN) {
                runs[next[symbol]++] = ended[r + 1];
                runs[next[symbol]++] = ended[r + 2];
            } else {
                for (int i = ended[r + 1]; i < ended[r + 2]; i++) {
                    postings[counts[(i >>> BLOCK_BITS) * codes + symbol]++] = (char) i;
                }
            }
        }

        // Negative stamps mark the fill pass, so the counting pass's stamps need no clearing.
        for (int id = 0; id < size; id++) {
            int length = encode(ordered[id >>> BLOCK_BITS][id & BLOCK_MASK], buffer);
            int stamp = -id - 1;
            int block = (id >>> BLOCK_BITS) * codes;
            char low = (char) id;
            for (int j = 0; j + 1 < length; j++) {
                int pair = buffer[j] << bits | buffer[j + 1];
                if (last[singles + pair] != stamp) {
                    last[singles + pair] = stamp;
                    postings[counts[block + singles + pair]++] = low;
                }
                if (j + 2 < length) {
                    int code = pairs + (pair << bits | buffer[j + 2]);
                    if (last[code] != stamp) {
                        last[code] = stamp;
                        postings[counts[block + code]++] = low;
                    }
                }
            }
        }
        this.keys = ordered;
        this.size = size;
        this.runOffsets = runOffsets;
        this.runs = runs;
        this.present = present;
        this.ranks = ranks;
        this.grams = grams;
        this.offsets = offsets;
        this.postings = postings;
    }

    @Override
    boolean forEachBaked(String part, Predicate<? super String> action) {
        int length = part.length();
        if (length == 0) {
            return emit(0, size, null, action);
        }
        int first = symbol(part.charAt(0));
        if (first < 0) {
            return true;
        }
        int singles = 1 << bits;
        if (length == 1) {
            String check = first == shared ? part : null;
            for (int r = runOffsets[first]; r < runOffsets[first + 1]; r += 2) {
                if (!emit(runs[r], runs[r + 1], check, action)) {
                    return false;
                }
            }
            return emit(gram(first), check, action);
        }
        int second = symbol(part.charAt(1));
        if (second < 0) {
            return true;
        }
        int pairs = singles + (1 << 2 * bits);
        int pair = first << bits | second;
        if (length == 2) {
            return emit(gram(singles + pair), first == shared || second == shared ? part : null, action);
        }
        if (length == 3) {
            int third = symbol(part.charAt(2));
            if (third < 0) {
                return true;
            }
            boolean exact = first != shared && second != shared && third != shared;
            return emit(gram(pairs + (pair << bits | third)), exact ? null : part, action);
        }

        // Each entry packs a list's length above its gram, so sorting puts the shortest list first.
        int count = length - 2;
        int blocks = keys.length;
        long[] lists = new long[count];
        for (int j = 0; j < count; j++) {
            int symbol = symbol(part.charAt(j + 2));
            if (symbol < 0) {
                return true;
            }
            int gram = gram(pairs + (pair << bits | symbol));
            if (gram < 0) {
                return true;
            }
            long total = 0;
            for (int b = 0, at = gram; b < blocks; b++,at += grams) {
                total += offsets[at + 1] - offsets[at];
            }
            lists[j] = total << 32 | gram;
            pair = (pair << bits | symbol) & (1 << 2 * bits) - 1;
        }
        Arrays.sort(lists);
        for (int b = 0; b < blocks; b++) {
            int at = b * grams;
            int gram = (int) lists[0];
            int from = offsets[at + gram];
            int to = offsets[at + gram + 1];
            if (to - from <= CHECK_BELOW) {
                if (!emit(keys[b], postings, from, to, part, action)) {
                    return false;
                }
                continue;
            }
            char[] candidates = Arrays.copyOfRange(postings, from, to);
            int kept = candidates.length;
            for (int i = 1; i < count && kept > CHECK_BELOW; i++) {
                if (lists[i] != lists[i - 1]) {
                    gram = (int) lists[i];
                    kept = intersect(candidates, kept, postings, offsets[at + gram], offsets[at + gram + 1]);
                }
            }
            if (!emit(keys[b], candidates, 0, kept, part, action)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hands {@code action} the keys at positions {@code from} to {@code to}.
     */
    private boolean emit(int from, int to, String check, Predicate<? super String> action) {
        while (from < to) {
            int block = from >>> BLOCK_BITS;
            int stop = Math.min(to, block + 1 << BLOCK_BITS);
            String[] keys = this.keys[block];
            int end = stop - (block << BLOCK_BITS);
            if (check == null && allAlive()) {
                for (int i = from & BLOCK_MASK; i < end; i++) {
                    if (!action.test(keys[i])) {
                        return false;
                    }
                }
            } else {
                for (int i = from & BLOCK_MASK; i < end; i++) {
                    String key = keys[i];
                    if ((check == null || key.contains(check)) && alive(key) && !action.test(key)) {
                        return false;
                    }
                }
            }
            from = stop;
        }
        return true;
    }

    /**
     * Hands {@code action} the keys on the posting list of {@code gram}, which is {@code -1} for a gram no key holds.
     */
    private boolean emit(int gram, String check, Predicate<? super String> action) {
        if (gram < 0) {
            return true;
        }
        for (int b = 0, at = gram; b < keys.length; b++,at += grams) {
            if (!emit(keys[b], postings, offsets[at], offsets[at + 1], check, action)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hands {@code action} the keys of {@code block} whose ids sit in {@code ids[from, to)}.
     */
    private boolean emit(String[] block, char[] ids, int from, int to, String check, Predicate<? super String> action) {
        if (check == null && allAlive()) {
            for (int i = from; i < to; i++) {
                if (!action.test(block[ids[i]])) {
                    return false;
                }
            }
            return true;
        }
        for (int i = from; i < to; i++) {
            String key = block[ids[i]];
            if ((check == null || key.contains(check)) && alive(key) && !action.test(key)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the number of the gram {@code code} among those the keys hold, or {@code -1}.
     */
    private int gram(int code) {
        long word = present[code >>> 6];
        long bit = 1L << code;
        return (word & bit) == 0 ? -1 : ranks[code >>> 6] + Long.bitCount(word & bit - 1);
    }

    /**
     * Returns the symbol of {@code c}, or {@code -1} if no key holds it.
     */
    private int symbol(char c) {
        return c < symbols.length ? symbols[c] : shared;
    }

    private int encode(String key, byte[] buffer) {
        byte[] symbols = this.symbols;
        byte fallback = (byte) shared;
        int length = key.length();
        for (int j = 0; j < length; j++) {
            char c = key.charAt(j);
            buffer[j] = c < symbols.length ? symbols[c] : fallback;
        }
        return length;
    }

}
