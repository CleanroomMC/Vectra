/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * Lower-cased item names shaped like a modpack's ingredient list, such as {@code "thermal:polished brimstone slab"}.
 * Mod ids and words are drawn from fixed pools, so common words repeat across many names the way they do in game.
 */
final class Names {

    private static final String[] SYLLABLES = {
            "ar", "bri", "cop", "dan", "el", "fer", "gra", "hel", "ir", "jun", "kel", "lum", "mag", "nit", "or", "pol",
            "quar", "ros", "sto", "tin", "ul", "ven", "wal", "xen", "yel", "zin", "ite", "ium", "ore", "ock"
    };

    private Names() { }

    static String[] generate(int size, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        String[] mods = new String[64];
        for (int i = 0; i < mods.length; i++) {
            mods[i] = word(random, 2 + random.nextInt(3));
        }
        String[] words = new String[2048];
        for (int i = 0; i < words.length; i++) {
            words[i] = word(random, 1 + random.nextInt(3));
        }
        Set<String> names = new LinkedHashSet<>();
        while (names.size() < size) {
            StringBuilder sb = new StringBuilder(32);

            // Skewed picks, so a few mods and words dominate like vanilla and its big content mods do.
            sb.append(mods[skewed(random, mods.length)]).append(':');
            int count = 1 + random.nextInt(3);
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    sb.append(' ');
                }
                sb.append(words[skewed(random, words.length)]);
            }
            names.add(sb.toString());
        }
        return names.toArray(new String[0]);
    }

    /**
     * Returns substrings of random names, so every query hits at least one name.
     */
    static String[] parts(String[] names, int length, int count, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        String[] parts = new String[count];
        for (int i = 0; i < count; i++) {
            String name;
            do {
                name = names[random.nextInt(names.length)];
            } while (name.length() < length);
            int from = random.nextInt(name.length() - length + 1);
            parts[i] = name.substring(from, from + length);
        }
        return parts;
    }

    /**
     * Returns prefixes of random names, cut after the mod id so queries reach past the shared namespace.
     */
    static String[] prefixes(String[] names, int extra, int count, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        String[] prefixes = new String[count];
        for (int i = 0; i < count; i++) {
            String name = names[random.nextInt(names.length)];
            int end = Math.min(name.length(), name.indexOf(':') + 1 + extra);
            prefixes[i] = name.substring(0, end);
        }
        return prefixes;
    }

    private static String word(SplittableRandom random, int syllables) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < syllables; i++) {
            sb.append(SYLLABLES[random.nextInt(SYLLABLES.length)]);
        }
        return sb.toString();
    }

    private static int skewed(SplittableRandom random, int bound) {
        double u = random.nextDouble();
        return (int) (u * u * bound);
    }

}
