/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Shares one array of constants per enum class, since {@link Class#getEnumConstants()} copies on every call. Callers
 * must not write to the array.
 */
public final class EnumUniverse {

    private static final ClassValue<Enum<?>[]> UNIVERSES = new ClassValue<>() {

        @Override
        protected Enum<?>[] computeValue(Class<?> type) {
            return (Enum<?>[]) type.getEnumConstants();
        }

    };

    private EnumUniverse() { }

    @SuppressWarnings("unchecked")
    public static <E extends Enum<E>> E[] of(Class<E> type) {
        if (!type.isEnum()) {
            throw new IllegalArgumentException("Not an enum: " + type);
        }
        return (E[]) UNIVERSES.get(type);
    }

    /**
     * Returns {@code true} if {@code key} is a constant of {@code type}. Constants with a body are instances of a
     * subclass, so the superclass counts too.
     *
     * @param key the object to check
     * @param type the enum class
     */
    public static boolean isConstantOf(Object key, Class<?> type) {
        Class<?> keyClass = key.getClass();
        return keyClass == type || keyClass.getSuperclass() == type;
    }

}
