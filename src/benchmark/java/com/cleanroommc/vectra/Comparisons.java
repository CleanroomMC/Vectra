/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.regex.Pattern;

public final class Comparisons {

    private static final String CASES = """
                                        Int2IntLayout get,fill,churn layout=vectra,fastutil,jdk keys=random,packed size=16,1048576
                                        Obj2IntLayout get,fill,churn layout=vectra,custom,fastutil,jdk keys=string,pos size=16,1048576
                                        HashMap get,fill,churn,addAndGet size=16,1048576
                                        LongMap get,fill,churn,addAndGet keys=random,blockpos112 size=16,1048576
                                        LongMap get,addAndGet keys=blockpos pair=long2int size=1048576
                                        RefMap get,fill,churn impl=vectra,fastutil,jdk size=16,1048576
                                        ImmutableMap intGet,stringGet impl=frozen,fastutil,jdk size=3000,786000
                                        WeakMap get,fill,churn pair=obj2int,obj2long,obj2obj,ref2int,ref2long,ref2obj,objset,refset size=16,1048576
                                        WeakMap addAndGet pair=obj2int,obj2long,obj2obj,ref2int,ref2long,ref2obj size=4096
                                        Set contains,fill,churn,iterate kind=hash type=int,long,obj,ref size=16,1048576
                                        Set contains,fill,churn,iterate kind=linked,tree type=int,long,obj size=16,1048576
                                        SortedMap get,floorKey,fill,churn,iterate size=16,262144
                                        LinkedMap get,touch,evict,iterate size=16,262144
                                        BiMap byId,byName,fill size=4096
                                        Multimap containsEntry,sumKey,fill size=1024,65536
                                        Table get,fill,churn size=16,262144
                                        List get,iterate,fill,indexOfMiss,insertRemoveMiddle size=16,262144
                                        StampedList get,iterate,mixed size=16,262144
                                        Deque fifo,lifo,fillDrain size=16,262144
                                        PriorityQueue reschedule,fillDrain size=16,262144
                                        EnumMap get,update
                                        EnumSet contains,toggle,iterate
                                        BitSet contains,toggle,iterate impl=vectra,jdk,fastutil
                                        BitSetSpike intersects,oscillate
                                        Supplier supplier,expiringSupplier
                                        Memoize intFunction,objFunction
                                        TextBuild prefix,substring size=1000,100000
                                        Prefix query size=1000,100000 extra=0,6
                                        Substring query size=1000,100000 length=1,3,6
                                        Stream setStream,keyStream,valueStream size=65536
                                        PrimitiveMap byteGet,tableGet impl=vectra,frozen,fastutil,jdk
                                        PrimitiveMap shortGet,charGet,floatGet,doubleGet,flip,editList
                                        ConcurrentMap get,mixed,churn pair=int2int,long2int,int2long,long2long,int2obj,long2obj,obj2int,obj2long,obj2obj,ref2int,ref2long,ref2obj impl=vectra,chm,fastutil size=65536
                                        ConcurrentMap get,churn pair=intset,longset,objset,refset impl=vectra,chm,fastutil size=65536
                                        ConcurrentMap get,mixed,churn pair=weakobj2int,weakobj2long,weakobj2obj,weakref2int,weakref2long,weakref2obj impl=vectra,jdk size=65536
                                        ConcurrentMap get,churn pair=weakobjset,weakrefset impl=vectra,jdk size=65536
                                        ConcurrentMap get pair=obj2objEqual,pos2int impl=vectra,chm,fastutil size=65536
                                        ConcurrentMap addAndGet,hotAddAndGet,revive pair=int2int,long2int,obj2obj,ref2obj impl=vectra,chm,fastutil size=65536
                                        """;

    private Comparisons() { }

    public static void main(String[] args) throws Exception {
        String mode = args.length == 0 ? "plan" : args[0];
        Pattern family = Pattern.compile(args.length > 1 ? args[1] : ".*");
        Pattern method = Pattern.compile(args.length > 2 ? args[2] : ".*");
        if (args.length > 3 && (!args[1].matches("[a-zA-Z0-9]+") || !args[2].matches("[a-zA-Z0-9]+"))) {
            throw new IllegalArgumentException("Choose one family and operation when setting parameters");
        }
        Path directory = Path.of("build", "reports", "comparisons", mode + "-" + System.currentTimeMillis());
        int count = 0;
        for (String line : CASES.lines().toList()) {
            String[] parts = line.split(" ");
            if (!family.matcher(parts[0]).matches()) {
                continue;
            }
            String[] operations = Arrays.stream(parts[1].split(","))
                    .filter(method.asMatchPredicate())
                    .toArray(String[]::new);
            if (operations.length == 0) {
                continue;
            }
            count++;
            parts[1] = String.join(",", operations);
            System.out.println(String.join(" ", parts));
            if (mode.equals("plan")) {
                continue;
            }
            var options = new OptionsBuilder()
                    .include("\\." + parts[0] + "Benchmark\\.(" + String.join("|", operations) + ")$")
                    .shouldFailOnError(true);
            for (int i = 2; i < parts.length; i++) {
                String[] param = parts[i].split("=");
                options.param(param[0], param[1].split(","));
            }
            for (int i = 3; i < args.length; i++) {
                String[] param = args[i].split("=");
                if (!param[0].equals("seed") && !param[0].equals("hitRate")) {
                    throw new IllegalArgumentException("Expected seed or hitRate");
                }
                options.param(param[0], param[1].split(","));
            }
            switch (mode) {
                case "screen" ->
                        options.forks(1)
                                .warmupIterations(2)
                                .warmupTime(TimeValue.milliseconds(300))
                                .measurementIterations(3)
                                .measurementTime(TimeValue.milliseconds(300));
                case "confirm" ->
                        options.forks(3)
                                .warmupIterations(3)
                                .warmupTime(TimeValue.seconds(1))
                                .measurementIterations(5)
                                .measurementTime(TimeValue.seconds(1));
                default -> throw new IllegalArgumentException("Expected plan, screen or confirm");
            }
            Files.createDirectories(directory);
            options.resultFormat(ResultFormatType.JSON)
                    .result(directory.resolve(count + "-" + parts[0] + ".json").toString());
            new Runner(options.build()).run();
        }
        if (count == 0) {
            throw new IllegalArgumentException("No matching comparisons");
        }
    }

}
