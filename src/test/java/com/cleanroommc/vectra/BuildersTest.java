/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.longs.LongSet;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BuildersTest {

    @Test
    void lists() {
        IntList.Builder ints = IntList.builder().add(3).addAll(1, 2).addAll(IntList.of(1));
        IntList intList = ints.build();
        assertThat(intList).isEqualTo(IntList.of(3, 1, 2, 1));
        assertThatThrownBy(() -> intList.add(4)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ints.add(4)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(ints::build).isInstanceOf(IllegalStateException.class);
        assertThat(IntList.builder(8).build()).isSameAs(IntList.of());

        LongList.Builder longs = LongList.builder(4).add(3).addAll(1, 2).addAll(LongList.of(1));
        assertThat(longs.build()).isEqualTo(LongList.of(3, 1, 2, 1));
        assertThatThrownBy(longs::build).isInstanceOf(IllegalStateException.class);
        assertThat(LongList.builder().build()).isSameAs(LongList.of());
    }

    @Test
    void sets() {
        IntSet.Builder ints = IntSet.builder().add(0).addAll(1, 2, 2).addAll(IntList.of(0, 3));
        IntSet intSet = ints.build();
        assertThat(intSet).isEqualTo(IntSet.of(0, 1, 2, 3));
        assertThatThrownBy(() -> intSet.add(4)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ints.add(4)).isInstanceOf(IllegalStateException.class);
        assertThat(IntSet.copyOf(intSet)).isSameAs(intSet);
        assertThat(IntSet.builder().build()).isSameAs(IntSet.of());

        LongSet.Builder longs = LongSet.builder(4).add(0).addAll(1, 2, 2).addAll(LongList.of(0, 3));
        assertThat(longs.build()).isEqualTo(LongSet.of(0, 1, 2, 3));
        assertThatThrownBy(() -> longs.add(4)).isInstanceOf(IllegalStateException.class);
        assertThat(LongSet.builder().build()).isSameAs(LongSet.of());
    }

    @Test
    void intKeyedMaps() {
        Int2IntMap.Builder ii = Int2IntMap.builder().put(0, 1).putAll(Int2IntMap.of(2, 3));
        Int2IntMap iiMap = ii.build();
        assertThat(iiMap).isEqualTo(Int2IntMap.of(0, 1, 2, 3));
        assertThatThrownBy(() -> iiMap.put(4, 5)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ii.put(4, 5)).isInstanceOf(IllegalStateException.class);
        assertThat(Int2IntMap.copyOf(iiMap)).isSameAs(iiMap);
        assertThat(Int2IntMap.builder().build()).isSameAs(Int2IntMap.of());
        assertThatThrownBy(() -> Int2IntMap.builder().put(0, 1).put(0, 1)).isInstanceOf(IllegalArgumentException.class);

        assertThat(Int2LongMap.builder(2).put(0, 1).putAll(Int2LongMap.of(2, 3)).build()).isEqualTo(Int2LongMap.of(0, 1,
                2, 3));
        assertThatThrownBy(() -> Int2LongMap.builder()
                .put(0, 1)
                .putAll(Int2LongMap.of(0, 2))).isInstanceOf(IllegalArgumentException.class);

        assertThat(Int2ObjMap.builder().put(0, "a").putAll(Int2ObjMap.of(2, "b")).build()).isEqualTo(Int2ObjMap.of(0,
                "a", 2, "b"));
        assertThatThrownBy(() -> Int2ObjMap.builder()
                .put(0, "a")
                .put(0, "b")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void longKeyedMaps() {
        assertThat(Long2IntMap.builder().put(0, 1).putAll(Long2IntMap.of(2, 3)).build()).isEqualTo(Long2IntMap.of(0, 1,
                2, 3));
        assertThatThrownBy(() -> Long2IntMap.builder()
                .put(0, 1)
                .put(0, 2)).isInstanceOf(IllegalArgumentException.class);

        Long2LongMap.Builder ll = Long2LongMap.builder(2).put(0, 1).putAll(Long2LongMap.of(2, 3));
        assertThat(ll.build()).isEqualTo(Long2LongMap.of(0, 1, 2, 3));
        assertThatThrownBy(ll::build).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Long2LongMap.builder()
                .put(0, 1)
                .put(0, 2)).isInstanceOf(IllegalArgumentException.class);

        assertThat(Long2ObjMap.builder().put(0, "a").putAll(Long2ObjMap.of(2, "b")).build()).isEqualTo(Long2ObjMap.of(0,
                "a", 2, "b"));
        assertThat(Long2ObjMap.builder().build()).isSameAs(Long2ObjMap.of());
    }

    @Test
    void objKeyedMaps() {
        assertThat(Obj2IntMap.builder().put("a", 1).putAll(Obj2IntMap.of("b", 2)).build()).isEqualTo(Obj2IntMap.of("a",
                1, "b", 2));
        assertThatThrownBy(() -> Obj2IntMap.builder().put(null, 1)).isInstanceOf(NullPointerException.class);

        assertThat(Obj2LongMap.builder(2).put("a", 1).putAll(Obj2LongMap.of("b", 2)).build()).isEqualTo(Obj2LongMap.of(
                "a", 1, "b", 2));
        assertThatThrownBy(() -> Obj2LongMap.builder()
                .put("a", 1)
                .put("a", 2)).isInstanceOf(IllegalArgumentException.class);

        Obj2ObjMap.Builder<String, String> oo = Obj2ObjMap.<String, String>builder()
                .put("a", "1")
                .putAll(Obj2ObjMap.of("b", "2"))
                .putAll(Map.of("c", "3"));
        Obj2ObjMap<String, String> ooMap = oo.build();
        assertThat(ooMap).isEqualTo(Obj2ObjMap.of("a", "1", "b", "2", "c", "3"));
        assertThatThrownBy(() -> ooMap.put("d", "4")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> oo.put("d", "4")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Obj2ObjMap.builder().put("a", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Obj2ObjMap.builder()
                .putAll(Map.of("a", "1"))
                .put("a", "2")).isInstanceOf(IllegalArgumentException.class);
    }

}
