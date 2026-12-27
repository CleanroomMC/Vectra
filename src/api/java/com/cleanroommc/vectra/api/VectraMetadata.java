/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Describes a declared Vectra interface. Read it with {@code type.getAnnotation(VectraMetadata.class)}.
 * Each {@code Object.class} slot consumes one generic argument in key, column, value order.
 * Fixed types such as the string keys of prefix maps consume none.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface VectraMetadata {

    VectraKind kind();

    int genericArity();

    /**
     * The closest JDK type. Multimaps and tables use {@link java.util.Map}.
     */
    Class<?> jdkEquivalent();

    /**
     * The key of a map or multimap, or the row of a table.
     */
    Class<?> keyType() default void.class;

    Class<?> columnType() default void.class;

    /**
     * The value of a map, multimap or table, or the element of a collection.
     */
    Class<?> valueType();

}
