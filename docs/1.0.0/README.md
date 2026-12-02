# Vectra 1.0.0

[All 23 posters (PDF)](posters/vectra-all-posters.pdf) · [Performance](#performance) · [Memory](#memory) · [Brand assets](#brand-assets)

## Performance

The [poster table](#performance-posters) lists the largest **win** recorded for each family and baseline. Seven poster highlights have
larger ratios that the benchmark classified as ties.

Ratios above 1 favor Vectra. For throughput, divide Vectra's score by the baseline. For elapsed time,
divide the baseline by Vectra's score. Chart colors use the ratio alone. Green means above 1.10×,
grey means 0.90× to 1.10× inclusive and red means below 0.90×. Each pair of bars has its own scale.

### Selected operations

Times include the entire operation described in each row. Tree scans visit every entry.

| Collection | Workload | Vectra | Baseline | Comparison |
|---|---|---:|---:|---|
| `Int2LongHashMap` | Increment an existing counter among 1,048,576 keys | 17.32 ns | 158.79 ns | JDK `HashMap.merge` |
| `Int2IntMap.copyOf` | Look up a key among 49,000 entries, 80% hits | 9.71 ns | 33.28 ns | JDK `Map.copyOf` with `getOrDefault` |
| `Long2LongSetMultimap` | Test membership among 65,536 pairs, 80% hits | 30.52 ns | 95.36 ns | JDK `HashMap` of hash sets |
| `IntBitSet` | Test membership among 1,048,576 possible IDs, roughly half present | 1.18 ns | 19.09 ns | fastutil `IntOpenHashSet` |
| `IntTreeSet` | Sum 65,536 elements | 9.53 µs | 2,140.45 µs | JDK `TreeSet` |
| `LongTreeSet` | Sum 65,536 elements | 21.49 µs | 2,224.88 µs | JDK `TreeSet` |
| `Int2IntTreeMap` | Scan 4,096 entries | 0.72 µs | 31.89 µs | JDK `TreeMap` entry iterator |
| `LongArrayDeque` | Remove the head and append at the tail, 16 elements | 1.78 ns | 21.28 ns | JDK `ArrayDeque` |
| `IntHeapPriorityQueue` | Remove the minimum and insert a value, 262,144 elements | 49.21 ns | 350.13 ns | JDK `PriorityQueue` |

The concurrent tests below report total throughput across eight threads in millions of operations per second.

| Collection | Workload | Vectra | Baseline | Comparison |
|---|---|---:|---:|---|
| `ConcurrentRef2IntHashMap` | Increment counters across 4,096 object identities with `addAndGet` | 229.25 | 1.30 | Synchronized fastutil `Reference2IntOpenHashMap.mergeInt` |
| `StampedIntList` | About nine indexed reads per write, 4,096 elements | 43.17 | 3.89 | Synchronized JDK `ArrayList` |

The weak-key lookup in the chart uses a synchronized JDK `WeakHashMap`.

[![Concurrent map and set comparisons against the JDK and fastutil](comparisons/png/04-concurrent-maps-and-sets.png)](posters/performance/04-concurrent-maps-and-sets.png)

[![Hash, linked and tree set comparisons against the JDK and fastutil](comparisons/png/05-hash-linked-tree-sets.png)](posters/performance/05-hash-linked-tree-sets.png)

### Performance posters

[Download the 18 performance posters (PDF).](posters/Vectra-benchmarks.pdf)

| Full results | Comparison | JDK win | fastutil win |
|---|---|---:|---:|
| [Hash maps](posters/performance/01-hash-maps.png) | [Chart](comparisons/png/01-hash-maps.png) | 9.17× | 2.32× |
| [Long and identity maps](posters/performance/02-long-and-identity-maps.png) | [Chart](comparisons/png/02-long-and-identity-maps.png) | 16.05× | 1.19× |
| [Table layouts](posters/performance/03-table-layouts.png) | [Chart](comparisons/png/03-table-layouts.png) | 10.00× | 2.24× |
| [Concurrent maps and sets](posters/performance/04-concurrent-maps-and-sets.png) | [Chart](comparisons/png/04-concurrent-maps-and-sets.png) | 95.73× | 175.96× |
| [Hash, linked, tree sets](posters/performance/05-hash-linked-tree-sets.png) | [Chart](comparisons/png/05-hash-linked-tree-sets.png) | 224.63× | 112.72× |
| [Enum and bit sets, enum maps](posters/performance/06-enum-and-bit-sets-enum-maps.png) | [Chart](comparisons/png/06-enum-and-bit-sets-enum-maps.png) | 5,194.51× | 16.12× |
| [Lists](posters/performance/07-lists.png) | [Chart](comparisons/png/07-lists.png) | 6.39× | 3.25× |
| [Stamped lists (8 threads)](posters/performance/08-stamped-lists-8-threads.png) | [Chart](comparisons/png/08-stamped-lists-8-threads.png) | 11.10× | 1,630.90× |
| [Deques and priority queues](posters/performance/09-deques-and-priority-queues.png) | [Chart](comparisons/png/09-deques-and-priority-queues.png) | 11.96× | 1.39× |
| [Linked and sorted maps](posters/performance/10-linked-and-sorted-maps.png) | [Chart](comparisons/png/10-linked-and-sorted-maps.png) | 44.27× | 37.63× |
| [Immutable maps](posters/performance/11-immutable-maps.png) | [Chart](comparisons/png/11-immutable-maps.png) | 3.43× | 2.17× |
| [Bimaps and multimaps](posters/performance/12-bimaps-and-multimaps.png) | [Chart](comparisons/png/12-bimaps-and-multimaps.png) | 3.59× | 1.70× |
| [Tables](posters/performance/13-tables.png) | [Chart](comparisons/png/13-tables.png) | 2.03× | 2.62× |
| [Streams](posters/performance/14-streams.png) | [Chart](comparisons/png/14-streams.png) | 8.93× | 1.31× |
| [Text indexes](posters/performance/15-text-indexes.png) | [Chart](comparisons/png/15-text-indexes.png) | 2.69× | N/A |
| [Primitive-key maps](posters/performance/16-primitive-key-maps.png) | [Chart](comparisons/png/16-primitive-key-maps.png) | 43.42× | 4.78× |
| [Weak maps](posters/performance/17-weak-maps.png) | [Chart](comparisons/png/17-weak-maps.png) | 3.12× | N/A |
| [Memoization and suppliers](posters/performance/18-memoization-and-suppliers.png) | [Chart](comparisons/png/18-memoization-and-suppliers.png) | 2.09× | N/A |

## Memory

A frozen 256 × 256 boolean table retained **8,272 bytes**. The mutable table retained **1,065,040 bytes**. The frozen measurement excludes the source table.

[![Retained heap for a full boolean table before and after freezing](memory/png/01-frozen-grid.png)](posters/memory/05-boolean-collections.png)

[![Retained bytes per entry for concurrent maps at two size ranges](memory/png/19-concurrent.png)](posters/memory/03-concurrent-maps-and-sets.png)

### Memory posters

| Full results | Selected comparisons |
|---|---|
| [Maps](posters/memory/01-maps.png) | [Int2Int](memory/png/11-Int2Int.png) · [Long2Int](memory/png/12-Long2Int.png) |
| [Sets and lists](posters/memory/02-sets-and-lists.png) | [Integer collections](memory/png/17-integer.png) · [Long collections](memory/png/18-long.png) |
| [Concurrent maps and sets](posters/memory/03-concurrent-maps-and-sets.png) | [Concurrent collections](memory/png/19-concurrent.png) |
| [Heap limits for one million entries](posters/memory/04-heap-limits-for-one-million-entries.png) | [Minimum heap limits](memory/png/20-heap-limits.png) |
| [Boolean collections](posters/memory/05-boolean-collections.png) | [JDK and fastutil](memory/png/16-boolean-collections.png) · [Frozen table](memory/png/01-frozen-grid.png) |

[Download the five memory posters (PDF).](posters/Vectra-memory-posters.pdf)

Retained heap measures live data after full collections. The heap limit test includes temporary space
during resizing.

## Graphics and source files

| Collection | PNG |
|---|---|
| Performance comparisons | [PNG](comparisons/png/) |
| Memory graphics | [PNG](memory/png/) |

## Brand assets

[Banner](brand/Vectra-banner.png) · [Logo on dark](brand/Vectra-logo-on-dark.png) · [Logo on light](brand/Vectra-logo-on-light.png) · [Mark](brand/Vectra-mark.png) · [Icon](brand/Vectra-icon.png) · [Favicon](brand/Vectra.ico) · [Layered V](brand/Vectra-trace.png)
