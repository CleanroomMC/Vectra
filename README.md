![Vectra 1.0.0 for Java 25](docs/1.0.0/brand/Vectra-banner.png)

<p align="center">
  <a href="https://github.com/CleanroomMC/Vectra/releases/latest"><img src="https://img.shields.io/github/v/release/CleanroomMC/Vectra?style=flat-square&amp;label=version&amp;labelColor=161F35&amp;color=CFFF56&amp;logo=github&amp;logoColor=white" alt="Latest release"></a>
  <a href="https://github.com/CleanroomMC/Vectra/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/CleanroomMC/Vectra/ci.yml?branch=master&amp;style=flat-square&amp;label=CI&amp;labelColor=161F35&amp;logo=githubactions&amp;logoColor=white" alt="CI status on master"></a>
  <img src="https://img.shields.io/badge/Java-25-54E4D4?style=flat-square&amp;labelColor=161F35&amp;logo=openjdk&amp;logoColor=white" alt="Java 25">
  <a href="build.gradle"><img src="https://img.shields.io/badge/runtime_dependencies-0-CFFF56?style=flat-square&amp;labelColor=161F35&amp;logo=gradle&amp;logoColor=white" alt="No runtime dependencies"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-LGPL--3.0--only-54E4D4?style=flat-square&amp;labelColor=161F35&amp;logo=gnu&amp;logoColor=white" alt="License LGPL-3.0-only"></a>
</p>

Vectra provides primitive and object collections in the module `com.cleanroommc.vectra`.
Primitive methods and cursors avoid boxing. Use `asMap()`, `asList()` or `asSet()` for a live JDK view.

```java
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;

Int2LongMap counts = Int2LongMap.create();
counts.addAndGet(42, 1L);
Int2LongMap snapshot = Int2LongMap.copyOf(counts);
```

[Benchmarks and memory measurements](docs/1.0.0/README.md) · [Concurrency](#concurrency) · [Slimming](#slimming)

## Choosing a collection

| Operation | Example | Trade-off |
|---|---|---|
| Look up keys or update counters | `Int2LongHashMap` | `addAndGet` treats a missing counter as zero. Iteration order is unspecified. |
| Keep insertion order | `Int2LongLinkedMap`, `IntLinkedSet` | You can move entries to either end. |
| Scan in sorted order or find neighboring keys | `Int2IntTreeMap`, `IntTreeSet` | B+ trees link their leaves for traversal. Lookups and updates take O(log n). |
| Test membership | `IntHashSet`, `IntBitSet` | Use bits for dense non-negative IDs. A hash set also handles negative and widely spaced values. |
| Intern equal objects | `ObjHashSet` | `addOrGet` returns the stored instance. Concurrent sets perform this step atomically. |
| Read by index or append | `IntArrayList` | Inserting at the front shifts the existing elements. |
| Add or remove at either end | `IntArrayDeque` | The circular buffer supports queues and stacks without indexed access. |
| Remove the smallest element | `IntHeapPriorityQueue` | A binary heap uses natural order or a comparator. |
| Look up a unique pair in either direction | `Int2ObjHashBiMap` | `inverse()` returns a live view. |
| Group values by key | `Long2LongListMultimap`, `Long2LongSetMultimap` | Lists preserve duplicates and insertion order. Sets support distinct pairs and membership tests. |
| Look up a cell by row and column | `IntInt2ObjHashTable` | Dense grids can use less space after `copyOf`. |
| Index enum constants | `EnumBitSet`, `Enum2IntMap` | Storage depends on the number of constants in the enum. |

The map and set interfaces expose factories such as `create()`, `linked()`, `tree()` and `concurrent()`.
Pass an expected size to a hash collection to avoid resizing during the initial fill.
Use `of`, `copyOf` or a builder for unmodifiable collections. `VectraCollectors` collects streams into mutable
or unmodifiable collections.

## Types and naming

`Int2LongMap` maps `int` keys to `long` values. Its interface lives in `api.map.ints` and its hash implementation
in `map.ints`, both under `com.cleanroommc.vectra`. The package names put the family before the key or element type.

| Name | Meaning |
|---|---|
| `Byte`, `Short`, `Char`, `Int`, `Long`, `Float`, `Double`, `Boolean` | The API uses the corresponding primitive. |
| `Obj` | Hash collections use `equals` and `hashCode`. |
| `Ref` | Keys or elements use `==` and `System.identityHashCode`. |
| `Custom` | A `HashStrategy` defines key equality and hashing. |
| `Weak` | The collection holds keys or elements through weak references. |
| `Concurrent`, `Stamped` | Concurrent maps and sets support atomic updates. Stamped lists use a `StampedLock`. |

### Runtime metadata

Read `@VectraMetadata` on a class and it will give you:
- Collection kind
- Closest corresponding JDK type
- Generic arity
- Types for the slots (key, column, value) - defaults to `void.class` if the slot isn't applicable to the collection
- Note: `Prefix2ObjMap<V>` has a fixed `String` key and one generic value rather than the expected two.

### Primitive values

- Numeric map lookups return zero for missing keys. Boolean maps return `false`. Use `containsKey`,
  `getOptional` or a distinct `getOrDefault` fallback when the default is a valid value.
- `byte`, `short`, `char` and `boolean` use `IntStream` and `OptionalInt`. Booleans use 0 and 1.
  `float` uses `DoubleStream` and `OptionalDouble`.
- Floating-point hash keys follow `Float.equals` and `Double.equals`. All NaNs compare equal. Signed zeroes
  are distinct. Natural ordering follows `Float.compare` and `Double.compare`.
- Boolean values work in lists, deques, maps, list multimaps and tables. There are no boolean keys, sets,
  priority queues, bimaps or set multimaps. `flip` inverts a boolean in a list, map or table and returns the
  new value. Flipping a missing map key inserts `true`.
- Byte-keyed hash maps index the 256 possible keys directly. Boolean lists, deques and single-threaded
  hash maps pack boolean values into bits.

### Tables

For two `int` coordinates, freezing a hash table with `copyOf` or a builder can replace the hash table with
a flat array. The table needs at least 16 cells and a bounding rectangle that fits in an array and is at least
one quarter full. A bitmap tracks missing cells only when the rectangle has gaps.

`IntInt2IntTable`, `IntInt2LongTable` and `IntInt2ObjTable` offer `concurrent()`. They pack both coordinates
into a single `long` and apply the concurrent map guarantees to each cell.

### Object lifetimes

Use `identity()` when equal instances must stay distinct. `ObjOrderedSet.identity()` also keeps insertion order. With `weak()` or `weakIdentity()`, the garbage collector
can clear the stored key even if an equal instance remains reachable.
Values are strong references, so a value that refers back to its key keeps the key alive.

In single-threaded weak maps, writes and `size()` remove queued entries. Call `Expungeable.expunge()` to drain the queue explicitly.

Weak lists implement `ObjSequence` because garbage collection can shift indices. They preserve insertion order
and allow duplicates, which suits listener lists.

### Text search

`PrefixArraySet` and `Prefix2YArrayMap` find keys starting with a prefix and support `longestPrefixOf`.
`SuffixGramSet` and `Suffix2YGramMap` find substrings anywhere in a key. Replace `Y` with the value type.
Both indexes can rebuild during a query, so concurrent queries need external synchronization.

### Memoization

`com.cleanroommc.vectra.memoize.Memoize` creates cached suppliers and functions.

- `supplier`, `intSupplier` and `longSupplier` compute once, or again after an optional `Duration`. `reset()` forgets
  the value. A failed computation caches nothing.
- `function`, `intFunction`, `intUnaryOperator` and related functions cache results in a concurrent map without eviction.
  The source function runs once per key, and other callers of that key wait for its result.

## Concurrency

### Maps and sets

- Single-key operations are atomic and linearizable.
- Lookups do not write, but may retry while a writer updates a slot.
- Mapping functions (`computeIfAbsent`, `merge`, `updateAndGet`, ...) run once per call. Other writes to the key wait
  for them, and lookups still see the value from before. Writing the same key from inside its function throws
  `IllegalStateException`. As with `ConcurrentHashMap`, a function should be short and should not update other keys of
  the same map, because two functions that do so can wait for each other forever.
- `size`, `forEach`, `clear`, cursors and streams are weakly consistent. Cursors and streams walk a snapshot taken
  when they are created.
- Operations over several keys (`putAll`, `containsAll`, `removeAll`, `removeIf`, `equals`, ...) are a series of
  single-key steps. `removeIf` removes an entry only if it still has the value the filter saw.
- On the `asMap()` view, `put`, `remove(key)`, `remove(key, value)` and `entrySet().remove(entry)` are atomic. The other
  compound methods it inherits from `java.util.Map`, such as `replace` and `merge`, are not.
- Object keys and object values must not be `null`.

Concurrent identity maps and sets can retain removed keys until a resize. Use the weak identity variants
if the collection must not keep those objects alive.

### Contention

| Where | Who waits | For what |
|---|---|---|
| A key whose mapping function is running | Writers of that key | The function to return |
| Table growth | Writers that need the larger table | The one thread allocating it. If its allocation fails, a waiter takes over |
| Slots guarded by a seqlock, including `Int2Long` and `Long2Long` | Readers and writers of that slot, and threads copying it | The writer that holds the slot |
| `Obj2Long` and `Obj2Double` | Readers and writers sharing a version | A writer publishing its key and value |
| `Obj2Long` and `Obj2Double` during growth | Writers finishing a resize | Threads copying the outstanding chunks |
| Weak and identity maps and sets during growth | Readers, writers and copiers of a slot being moved | The one thread copying that entry |
| Weak maps and sets | Writers and `size` | The internal lock of the `ReferenceQueue`, only while cleared keys are queued |

### Lists

Each operation on a stamped list is atomic for that list.

- `get`, `size` and the ends read optimistically. They take no lock unless a write overlaps them.
- Scans such as `indexOf` and `contains` take the read lock. Writes take the write lock.
- Iterators, `forEach`, `forEachWhile` and streams walk a snapshot, so the action runs without the lock and may
  modify the list. Iterators do not support `remove`.
- The functions given to `removeIf` and the update methods (`updateAndGet`, `getAndAccumulate`, ...) run under the
  write lock and must not access the list.
- Bulk operations read the other collection before locking this list. Changes to that collection after the read
  do not affect the operation.
- `reversed()` and `asList()` pass single calls through. Anything that spans elements there, such as iteration, makes
  several calls and can see several states.
- The weak forms take the write lock for `size` as well, because dropping cleared elements is a write.

## Slimming

The Vectra jar can write a copy of itself that holds only the classes your code reaches. A program that uses a few
collections typically ships 100 to 300 KB of Vectra instead of the whole jar.

```
java -jar vectra.jar --out <jar> [--merge] [--relocate <from>=<to>]... [--keep <class>]... <input>...
```

| Option | Effect |
|---|---|
| `<input>` | A jar or class directory to scan, either yours or a library's that uses Vectra |
| `--out` | The jar to write |
| `--merge` | Also writes the inputs into the output, giving one jar with your code and its part of Vectra |
| `--relocate` | Moves a package prefix in class names, descriptors, signatures, resource paths and the module name |
| `--keep` | Keeps a class whole, for classes you only load by name |

- A static method is kept only when something calls it. Instance members of kept classes are always kept.
- Without `--merge` the output is still the `com.cleanroommc.vectra` module, minus the exports of packages that ended up
  empty. With `--relocate` the module name moves too.
- With `--merge` your module descriptor stops requiring Vectra, and Vectra's own descriptor is left out.
- Declare Vectra as `compileOnly` (Gradle) or `provided` (Maven), because the output carries the classes it needs.
- Reflection is not followed. `Class.forName` with a Vectra name needs `--keep`. Relocation does not rewrite dotted
  names in strings.

### Gradle

The slim jar replaces the full jar, relocated and merged into your own jar:

```groovy
dependencies {
    compileOnly 'com.cleanroommc:vectra:1.0.0'
}

def slimJar = tasks.register('slimJar', JavaExec) {
    def appJar = tasks.named('jar').flatMap { it.archiveFile }
    def slim = layout.buildDirectory.file('libs/app-slim.jar')
    inputs.file(appJar)
    outputs.file(slim)
    classpath = configurations.compileClasspath
    mainClass = 'com.cleanroommc.vectra.slim.Slim'
    args '--merge', '--relocate', 'com.cleanroommc.vectra=com.example.app.vectra',
            '--out', slim.get().asFile.path, appJar.get().asFile.path
}

tasks.named('assemble') {
    dependsOn slimJar
}
```

With [Shadow](https://gradleup.com/shadow/), slim Vectra on its own and let Shadow merge and relocate it with your other
dependencies:

```groovy
configurations {
    vectraSlim
}

def slimVectra = tasks.register('slimVectra', JavaExec) {
    def classes = sourceSets.main.output.classesDirs
    def slim = layout.buildDirectory.file('vectra/vectra-slim.jar')
    inputs.files(classes)
    outputs.file(slim)
    classpath = configurations.compileClasspath
    mainClass = 'com.cleanroommc.vectra.slim.Slim'
    args(['--out', slim.get().asFile.path] + classes.files*.path)
}

dependencies {
    compileOnly 'com.cleanroommc:vectra:1.0.0'
    vectraSlim files(slimVectra)
}

tasks.named('shadowJar') {
    configurations = [project.configurations.runtimeClasspath, project.configurations.vectraSlim]
    relocate 'com.cleanroommc.vectra', 'com.example.app.vectra'
}
```

### Maven

`exec-maven-plugin` runs after `maven-jar-plugin` in the `package` phase and writes the merged jar next to yours:

```xml
<dependency>
    <groupId>com.cleanroommc</groupId>
    <artifactId>vectra</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

```xml
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>exec-maven-plugin</artifactId>
    <version>3.5.0</version>
    <executions>
        <execution>
            <id>slim-vectra</id>
            <phase>package</phase>
            <goals>
                <goal>exec</goal>
            </goals>
            <configuration>
                <executable>java</executable>
                <classpathScope>compile</classpathScope>
                <arguments>
                    <argument>-classpath</argument>
                    <classpath/>
                    <argument>com.cleanroommc.vectra.slim.Slim</argument>
                    <argument>--merge</argument>
                    <argument>--relocate</argument>
                    <argument>com.cleanroommc.vectra=com.example.app.vectra</argument>
                    <argument>--out</argument>
                    <argument>${project.build.directory}/${project.build.finalName}-slim.jar</argument>
                    <argument>${project.build.directory}/${project.build.finalName}.jar</argument>
                </arguments>
            </configuration>
        </execution>
    </executions>
</plugin>
```
