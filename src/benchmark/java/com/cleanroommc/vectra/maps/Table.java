/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import java.util.function.IntSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongToIntFunction;

/**
 * One map under test, adapted to {@code long} keys and {@code int} values. Each fork builds one, so every call site
 * stays monomorphic.
 */
record Table(IntSupplier count, LongToIntFunction lookup, Put store, LongConsumer delete, Add add) {

    int size() {
        return count.getAsInt();
    }

    int get(long key) {
        return lookup.applyAsInt(key);
    }

    void put(long key, int value) {
        store.put(key, value);
    }

    void remove(long key) {
        delete.accept(key);
    }

    int addAndGet(long key, int delta) {
        return add.apply(key, delta);
    }

    interface Put {

        void put(long key, int value);

    }

    interface Add {

        int apply(long key, int delta);

    }

}
