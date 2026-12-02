/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.text.Prefix2IntMap;
import com.cleanroommc.vectra.api.text.PrefixSet;
import com.cleanroommc.vectra.api.text.Suffix2ObjMap;
import com.cleanroommc.vectra.api.text.SuffixSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextIndexTest {

    private static String word(SplittableRandom random, String alphabet, int maxLength) {
        int length = random.nextInt(maxLength + 1);
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    private static Set<String> expected(Set<String> ref, String query, BiPredicate<String, String> match) {
        return ref.stream().filter(k -> match.test(k, query)).collect(Collectors.toSet());
    }

    private static void fuzz(long seed, String alphabet, boolean prefix) {
        SplittableRandom random = new SplittableRandom(seed);
        Set<String> ref = new HashSet<>();
        BiPredicate<String, String> match = prefix ? String::startsWith : String::contains;
        PrefixSet prefixes = new PrefixArraySet();
        SuffixSet parts = new SuffixGramSet();
        for (int op = 0; op < 20_000; op++) {
            String w = word(random, alphabet, 8);
            switch (random.nextInt(10)) {
                case 0, 1, 2, 3 -> {
                    boolean added = ref.add(w);
                    assertThat(prefix ? prefixes.add(w) : parts.add(w)).isEqualTo(added);
                }
                case 4, 5 -> {
                    boolean removed = ref.remove(w);
                    assertThat(prefix ? prefixes.remove(w) : parts.remove(w)).isEqualTo(removed);
                }
                case 6 -> {
                    if (random.nextInt(200) == 0) {
                        ref.clear();
                        if (prefix) {
                            prefixes.clear();
                        } else {
                            parts.clear();
                        }
                    }
                }
                default -> {
                    String q = word(random, alphabet, 6);
                    Set<String> want = expected(ref, q, match);
                    List<String> got = new ArrayList<>();
                    if (prefix) {
                        prefixes.forEachStartingWith(q, got::add);
                        assertThat(prefixes.countStartingWith(q)).isEqualTo(want.size());
                        assertThat(prefixes.anyStartsWith(q)).isEqualTo(!want.isEmpty());
                    } else {
                        parts.forEachContaining(q, got::add);
                        assertThat(parts.countContaining(q)).isEqualTo(want.size());
                        assertThat(parts.anyContains(q)).isEqualTo(!want.isEmpty());
                    }
                    assertThat(got).doesNotHaveDuplicates();
                    assertThat(new HashSet<>(got)).isEqualTo(want);
                }
            }
            assertThat(prefix ? prefixes.size() : parts.size()).isEqualTo(ref.size());
        }
    }

    @Test
    void initialBuildKeepsTheOwnersKeys() {
        var prefixes = new PrefixArraySet();
        var parts = new SuffixGramSet();
        prefixes.add("ore");
        parts.add("ore");
        var prefixIterator = prefixes.iterator();
        var partIterator = parts.iterator();
        prefixIterator.next();
        partIterator.next();
        prefixIterator.remove();
        partIterator.remove();
        prefixes.add("ore");
        parts.add("ore");
        assertThat(prefixes.countStartingWith("ore")).isOne();
        assertThat(parts.countContaining("ore")).isOne();

        for (int i = 0; i < 512; i++) {
            prefixes.add("ore" + i);
            parts.add("ore" + i);
        }
        assertThat(prefixes.countStartingWith("ore")).isEqualTo(513);
        assertThat(parts.countContaining("ore")).isEqualTo(513);
        assertThat(prefixes.size()).isEqualTo(513);
        assertThat(parts.size()).isEqualTo(513);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1, 2, 3 })
    void prefixMatchesBruteForce(long seed) {
        fuzz(seed, "abc", true);
        fuzz(seed, "abcdefghijklmnop", true);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1, 2, 3 })
    void substringMatchesBruteForce(long seed) {
        fuzz(seed, "ab", false);
        fuzz(seed, "abcdefghij\0", false);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1, 2, 3 })
    void substringWithSharedSymbols(long seed) {
        StringBuilder alphabet = new StringBuilder();
        for (char c = '!'; c < '!' + 90; c++) {
            alphabet.append(c);
        }
        alphabet.append("\u00e9\u4e2d\uffff");
        fuzz(seed, alphabet.toString(), false);
    }

    @Test
    void substringAcrossBlocks() {
        SplittableRandom random = new SplittableRandom(4);
        Set<String> ref = new HashSet<>();
        SuffixSet parts = new SuffixGramSet();
        while (ref.size() < 150_000) {
            String w = word(random, "abcdefghijklmnopqrstuvwxyz :", 12);
            ref.add(w);
            parts.add(w);
        }
        for (int i = 0; i < 300; i++) {
            String q = word(random, "abcdefghijklmnopqrstuvwxyz :", 6);
            if (i == 150) {
                List<String> gone = ref.stream().filter(k -> k.indexOf('q') >= 0).toList();
                gone.forEach(ref::remove);
                gone.forEach(parts::remove);
            }
            Set<String> got = new HashSet<>();
            parts.forEachContaining(q, got::add);
            assertThat(got).isEqualTo(expected(ref, q, String::contains));
        }
    }

    @Test
    void longRepeats() {
        SuffixSet set = new SuffixGramSet();
        for (int i = 0; i < 600; i++) {
            set.add("a".repeat(i % 40) + "b" + i);
        }
        assertThat(set.countContaining("aaab")).isEqualTo((int) set.stream().filter(s -> s.contains("aaab")).count());
        assertThat(set.countContaining("")).isEqualTo(600);
        assertThat(set.countContaining("b59")).isEqualTo(11);
    }

    @Test
    void mapsTrackKeys() {
        Prefix2IntMap counts = Prefix2IntMap.create();
        for (int i = 0; i < 1000; i++) {
            counts.addAndGet("item" + (i % 300), 1);
        }
        assertThat(counts.countStartingWith("item1")).isEqualTo(111);
        Map<String, Integer> seen = new HashMap<>();
        counts.forEachStartingWith("item29", seen::put);
        assertThat(seen).containsEntry("item29", 4).containsEntry("item299", 3).hasSize(11);
        counts.removeIf((k, v) -> v == 3);
        assertThat(counts.anyStartsWith("item299")).isFalse();
        assertThat(counts.longestPrefixOf("item12345")).isEqualTo("item12");
        counts.asMap().put("zzz", 1);
        assertThat(counts.anyStartsWith("zz")).isTrue();

        Suffix2ObjMap<String> names = Suffix2ObjMap.<String>builder()
                .put("minecraft:stone", "Stone")
                .put("minecraft:cobblestone", "Cobblestone")
                .build();
        assertThat(names.keysContaining("stone")).hasSize(2);
        assertThat(names.keysContaining("cobble")).containsExactly("minecraft:cobblestone");
        assertThatThrownBy(() -> names.put("a", "b")).isInstanceOf(UnsupportedOperationException.class);
        assertThat(PrefixSet.of("ab", "abc").longestPrefixOf("abcd")).isEqualTo("abc");
    }

}
