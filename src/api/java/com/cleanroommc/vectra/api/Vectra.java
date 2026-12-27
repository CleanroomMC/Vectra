/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api;

public interface Vectra {

    /**
     * Returns the sort of structure that this is.
     */
    VectraKind kind();

    /**
     * Returns the closest JDK type to this structure, and the types it holds.
     * Multimaps and tables report {@link java.util.Map}, as the JDK has nothing closer.
     */
    Type jdkEquivalent();

    /**
     * Returns the number of type parameters that the structure's interface declares.
     * Such as 0 for {@code IntList}, 1 for {@code Obj2IntMap<K>} and 3 for {@code ObjObj2ObjTable<R, C, V>}.
     * A type that the interface fixes does not count, such as the {@code String} keys of a prefix map.
     */
    default int genericArity() {
        Type type = jdkEquivalent();
        return (type.keyType() == Object.class ? 1 : 0) + (type.columnType() == Object.class ? 1 : 0)
                + (type.valueType() == Object.class ? 1 : 0);
    }

    /**
     * Describes the JDK type that a structure corresponds to, and the types it holds.
     *
     * <ul>
     *  <li>{@code equivalentType}: the matching JDK interface or class.
     *  <li>{@code keyType}: the key type of a map or multimap, or the row type of a table.
     *      {@code void.class} for other collections.
     *  <li>{@code columnType}: the column type of a table. {@code void.class} for everything else.
     *  <li>{@code valueType}: the value type of a map, multimap or table, or the element type of other collections.
     * </ul>
     */
    record Type(Class<?> equivalentType, Class<?> keyType, Class<?> columnType, Class<?> valueType) {

        public boolean isKeyPrimitive() {
            return keyType != void.class && keyType.isPrimitive();
        }

        public boolean isColumnPrimitive() {
            return columnType != void.class && columnType.isPrimitive();
        }

        public boolean isValuePrimitive() {
            return valueType != void.class && valueType.isPrimitive();
        }

    }

}
