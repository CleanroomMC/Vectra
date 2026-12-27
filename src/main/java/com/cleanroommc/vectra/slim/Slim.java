/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.slim;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.CodeModel;
import java.lang.classfile.FieldModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.attribute.ModuleAttribute;
import java.lang.classfile.attribute.ModulePackagesAttribute;
import java.lang.classfile.constantpool.ClassEntry;
import java.lang.classfile.constantpool.ConstantDynamicEntry;
import java.lang.classfile.constantpool.MemberRefEntry;
import java.lang.classfile.constantpool.MethodHandleEntry;
import java.lang.classfile.constantpool.MethodTypeEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.instruction.ConstantInstruction;
import java.lang.classfile.instruction.ExceptionCatch;
import java.lang.classfile.instruction.FieldInstruction;
import java.lang.classfile.instruction.InvokeDynamicInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.classfile.instruction.NewMultiArrayInstruction;
import java.lang.classfile.instruction.NewObjectInstruction;
import java.lang.classfile.instruction.NewReferenceArrayInstruction;
import java.lang.classfile.instruction.TypeCheckInstruction;
import java.lang.constant.ModuleDesc;
import java.lang.invoke.MethodHandleInfo;
import java.lang.reflect.AccessFlag;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.jar.Attributes.Name;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Writes a copy of the Vectra jar that holds only the classes an application reaches.
 *
 * <p>Usage: {@code java -jar vectra.jar --out <jar> [--merge] [--relocate <from>=<to>]... [--keep <class>]...
 * <input>...}
 *
 * <p>Each input is a jar or a class directory of the application, or of a library that uses Vectra. Every class they
 * reference is kept, along with its instance members and everything those reach. A static method is kept only when
 * something calls it, so wide helper classes and the static factories on the API interfaces stay narrow. Enums keep all
 * of their static methods because the JDK calls {@code values()} reflectively. {@code --keep} keeps a class whole, for
 * classes the application only loads by name. The module descriptor drops exports of packages that end up empty.
 *
 * <p>{@code --relocate} moves a package prefix, given in dotted form, everywhere in the output: class names,
 * descriptors, signatures, resource paths and the module name. {@code --merge} also writes the inputs into the output,
 * relocated by the same rules, so the result is one jar with the application and its part of Vectra. The application's
 * module descriptor then stops requiring Vectra, and Vectra's own descriptor is left out.
 */
public final class Slim {

    private static final Pattern DESCRIPTOR_CLASS = Pattern.compile("L([^;]+);");

    private final Map<String, ClassModel> classes = new HashMap<>();
    private final Map<String, byte[]> classBytes = new HashMap<>();
    private final Set<String> whole = new HashSet<>();
    private final Set<String> keptClasses = new HashSet<>();
    private final Set<String> keptStatics = new HashSet<>();
    private final ArrayDeque<String> pending = new ArrayDeque<>();
    private final List<Relocation> relocations = new ArrayList<>();

    private Slim() { }

    public static void main(String[] args) throws IOException, URISyntaxException {
        Slim slim = new Slim();
        Path out = null;
        boolean merge = false;
        List<String> keep = new ArrayList<>();
        List<Path> inputs = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--out" -> out = Path.of(args[++i]);
                case "--merge" -> merge = true;
                case "--keep" -> keep.add(args[++i].replace('.', '/'));
                case "--relocate" -> {
                    String[] rule = args[++i].split("=", -1);
                    if (rule.length != 2 || rule[0].isEmpty() || rule[1].isEmpty()) {
                        fail("--relocate expects <from>=<to>, got " + args[i]);
                    }
                    slim.relocations.add(Relocation.of(rule[0], rule[1]));
                }
                default -> inputs.add(Path.of(args[i]));
            }
        }
        if (out == null || inputs.isEmpty()) {
            fail("Usage: java -jar vectra.jar --out <jar> [--merge] [--relocate <from>=<to>]... [--keep <class>]... "
                            + "<input>...");
        }
        Path vectra = Path.of(Slim.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Map<String, byte[]> resources = new TreeMap<>();
        read(vectra, (name, bytes) -> {
            if (name.endsWith(".class")) {
                ClassModel model = ClassFile.of().parse(bytes);
                String internal = model.thisClass().asInternalName();
                slim.classes.put(internal, model);
                slim.classBytes.put(internal, bytes);
            } else {
                resources.put(name, bytes);
            }
        });
        for (String name : keep) {
            if (!slim.classes.containsKey(name)) {
                fail("--keep " + name.replace('/', '.') + " is not a Vectra class");
            }
            slim.whole.add(name);
            slim.pending.add(name);
        }
        Map<String, byte[]> merged = new TreeMap<>();
        for (Path input : inputs) {
            read(input, (name, bytes) -> {
                if (name.endsWith(".class") && !name.endsWith("module-info.class")) {
                    slim.scanClass(ClassFile.of().parse(bytes), true);
                }
                merged.putIfAbsent(name, bytes);
            });
        }
        slim.drain();
        long size = slim.write(out, resources, merge ? merged : Map.of());
        System.out.printf("Kept %d of %d classes, %d bytes written to %s%n", slim.keptClasses.size(),
                slim.classes.size(), size, out);
    }

    private static void fail(String message) {
        System.err.println(message);
        System.exit(2);
    }

    private static void read(Path path, EntryConsumer consumer) throws IOException {
        if (Files.isDirectory(path)) {
            try (Stream<Path> files = Files.walk(path)) {
                for (Path file : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                    consumer.accept(path.relativize(file).toString().replace('\\', '/'), Files.readAllBytes(file));
                }
            }
            return;
        }
        try (JarFile jar = new JarFile(path.toFile())) {
            for (JarEntry entry : (Iterable<JarEntry>) jar.stream()::iterator) {
                if (!entry.isDirectory()) {
                    consumer.accept(entry.getName(), jar.getInputStream(entry).readAllBytes());
                }
            }
        }
    }

    /**
     * Drops the requirement on Vectra, now that its classes live in the same jar. The package list is dropped too,
     * so the module system finds the merged packages by scanning the jar.
     */
    private static ClassTransform mergedModule(String vectraName) {
        return (builder, element) -> {
            switch (element) {
                case ModuleAttribute module ->
                        builder.with(ModuleAttribute.of(module.moduleName(), module.moduleFlagsMask(),
                                module.moduleVersion().orElse(null),
                                module.requires()
                                        .stream()
                                        .filter(require -> !require.requires().name().equalsString(vectraName))
                                        .toList(),
                                module.exports(), module.opens(), module.uses(), module.provides()));
                case ModulePackagesAttribute _ -> { }
                default -> builder.with(element);
            }
        };
    }

    private static void put(JarOutputStream jar, String name, byte[] bytes) throws IOException {
        jar.putNextEntry(new JarEntry(name));
        jar.write(bytes);
        jar.closeEntry();
    }

    private void drain() {
        while (!pending.isEmpty()) {
            String node = pending.poll();
            int dot = node.indexOf('.');
            if (dot < 0) {
                if (keptClasses.add(node)) {
                    scanClass(classes.get(node), whole.contains(node));
                }
            } else {
                resolveStatic(node.substring(0, dot), node.substring(dot + 1));
            }
        }
    }

    /**
     * Static methods resolve through the superclass chain, so a call through a subclass reaches a static declared
     * higher up.
     */
    private void resolveStatic(String owner, String nameAndType) {
        for (ClassModel model = classes.get(owner); model != null;) {
            for (MethodModel method : model.methods()) {
                if (nameAndType.equals(method.methodName().stringValue() + method.methodType().stringValue())) {
                    String internal = model.thisClass().asInternalName();
                    if (keptStatics.add(internal + '.' + nameAndType)) {
                        addClass(internal);
                        scanMethod(method);
                    }
                    return;
                }
            }
            model = model.superclass().map(entry -> classes.get(entry.asInternalName())).orElse(null);
        }
    }

    private void scanClass(ClassModel model, boolean allStatics) {
        model.superclass().ifPresent(this::addClass);
        model.interfaces().forEach(this::addClass);
        model.findAttribute(Attributes.runtimeVisibleAnnotations())
                .ifPresent(attribute -> attribute.annotations()
                        .forEach(annotation -> addDescriptor(annotation.className().stringValue())));
        model.findAttribute(Attributes.nestHost()).ifPresent(host -> addClass(host.nestHost()));
        for (FieldModel field : model.fields()) {
            addDescriptor(field.fieldType().stringValue());
        }
        boolean keepStatics = allStatics
                || model.superclass().map(entry -> entry.asInternalName().equals("java/lang/Enum")).orElse(false);
        for (MethodModel method : model.methods()) {
            String name = method.methodName().stringValue();
            if (keepStatics
                    || !method.flags().has(AccessFlag.STATIC)
                    || name.equals("<clinit>")
                    || name.equals("$deserializeLambda$")) {
                if (method.flags().has(AccessFlag.STATIC)) {
                    keptStatics.add(model.thisClass().asInternalName() + '.' + name
                                    + method.methodType().stringValue());
                }
                scanMethod(method);
            }
        }
    }

    private void scanMethod(MethodModel method) {
        addDescriptor(method.methodType().stringValue());
        method.findAttribute(Attributes.code()).ifPresent(this::scanCode);
    }

    private void scanCode(CodeModel code) {
        code.forEach(element -> {
            switch (element) {
                case FieldInstruction field -> {
                    addClass(field.owner());
                    addDescriptor(field.typeSymbol().descriptorString());
                }
                case InvokeInstruction invoke -> addMember(invoke.method(), invoke.opcode() == Opcode.INVOKESTATIC);
                case InvokeDynamicInstruction indy -> {
                    addEntry(indy.invokedynamic().bootstrap().bootstrapMethod());
                    indy.invokedynamic().bootstrap().arguments().forEach(this::addEntry);
                    addDescriptor(indy.typeSymbol().descriptorString());
                }
                case TypeCheckInstruction check -> addClass(check.type());
                case NewObjectInstruction create -> addClass(create.className());
                case NewReferenceArrayInstruction array -> addClass(array.componentType());
                case NewMultiArrayInstruction array -> addClass(array.arrayType());
                case ConstantInstruction.LoadConstantInstruction load -> addEntry(load.constantEntry());
                case ExceptionCatch handler -> handler.catchType().ifPresent(this::addClass);
                default -> { }
            }
        });
    }

    private void addEntry(PoolEntry entry) {
        switch (entry) {
            case ClassEntry type -> addClass(type);
            case MethodTypeEntry type -> addDescriptor(type.descriptor().stringValue());
            case MethodHandleEntry handle ->
                    addMember(handle.reference(), handle.kind() == MethodHandleInfo.REF_invokeStatic);
            case ConstantDynamicEntry dynamic -> {
                addEntry(dynamic.bootstrap().bootstrapMethod());
                dynamic.bootstrap().arguments().forEach(this::addEntry);
                addDescriptor(dynamic.type().stringValue());
            }
            default -> { }
        }
    }

    private void addMember(MemberRefEntry member, boolean isStatic) {
        addClass(member.owner());
        String type = member.type().stringValue();
        addDescriptor(type);
        String owner = member.owner().asInternalName();
        if (isStatic && classes.containsKey(owner)) {
            pending.add(owner + '.' + member.name().stringValue() + type);
        }
    }

    private void addClass(ClassEntry entry) {
        String name = entry.asInternalName();
        if (name.startsWith("[")) {
            addDescriptor(name);
        } else {
            addClass(name);
        }
    }

    private void addClass(String name) {
        if (classes.containsKey(name) && !keptClasses.contains(name)) {
            pending.add(name);
        }
    }

    private void addDescriptor(String descriptor) {
        Matcher matcher = DESCRIPTOR_CLASS.matcher(descriptor);
        while (matcher.find()) {
            addClass(matcher.group(1));
        }
    }

    /**
     * Writes the kept Vectra classes, then the merged inputs, which win when both hold the same path.
     */
    private long write(Path out, Map<String, byte[]> resources, Map<String, byte[]> merged) throws IOException {
        Set<String> packages = new HashSet<>();
        for (String name : keptClasses) {
            packages.add(name.substring(0, name.lastIndexOf('/')));
        }
        Map<String, byte[]> entries = new TreeMap<>(resources);
        ClassModel module = classes.get("module-info");
        if (module != null && merged.isEmpty()) {
            entries.put("module-info.class", ClassFile.of().transformClass(module, vectraModule(packages)));
        }
        for (String name : keptClasses) {
            ClassModel model = classes.get(name);
            Predicate<MethodModel> unused = method -> method.flags().has(AccessFlag.STATIC)
                    && !keptStatics.contains(name + '.' + method.methodName().stringValue()
                                    + method.methodType().stringValue());
            entries.put(name + ".class", model.methods().stream().anyMatch(unused)
                            ? ClassFile.of()
                                    .transformClass(model,
                                            ClassTransform.dropping(element -> element instanceof MethodModel method
                                                    && unused.test(method)))
                            : classBytes.get(name));
        }
        entries.putAll(merged);
        if (!merged.isEmpty() && module != null && merged.containsKey("module-info.class")) {
            String vectraName = module.findAttribute(Attributes.module())
                    .orElseThrow()
                    .moduleName()
                    .name()
                    .stringValue();
            entries.put("module-info.class", ClassFile.of()
                            .transformClass(ClassFile.of().parse(merged.get("module-info.class")),
                                    mergedModule(vectraName)));
        }
        Manifest manifest = new Manifest();
        byte[] original = entries.remove(JarFile.MANIFEST_NAME);
        if (original != null) {
            manifest.read(new ByteArrayInputStream(original));
        }
        if (merged.isEmpty()) {
            manifest.getMainAttributes().remove(Name.MAIN_CLASS);
        }
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(out), manifest)) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                String name = entry.getKey();
                byte[] bytes = entry.getValue();
                if (!relocations.isEmpty()) {
                    name = relocate(name);
                    if (name.endsWith(".class")) {
                        bytes = relocateClass(bytes);
                    }
                }
                put(jar, name, bytes);
            }
        }
        return Files.size(out);
    }

    private ClassTransform vectraModule(Set<String> packages) {
        return (builder, element) -> {
            switch (element) {
                case ModuleAttribute module ->
                        builder.with(ModuleAttribute.of(ModuleDesc.of(relocate(module.moduleName()
                                                        .name()
                                                        .stringValue()
                                                        .replace('.', '/')).replace('/', '.')),
                                descriptor -> {
                                    descriptor.moduleFlags(module.moduleFlagsMask());
                                    module.moduleVersion()
                                            .ifPresent(version -> descriptor.moduleVersion(version.stringValue()));
                                    module.requires().forEach(descriptor::requires);
                                    module.exports()
                                            .stream()
                                            .filter(export -> packages.contains(export.exportedPackage()
                                                            .name()
                                                            .stringValue()))
                                            .forEach(descriptor::exports);
                                    module.opens()
                                            .stream()
                                            .filter(open -> packages.contains(open.openedPackage()
                                                            .name()
                                                            .stringValue()))
                                            .forEach(descriptor::opens);
                                    module.uses().forEach(use -> descriptor.uses(use.asSymbol()));
                                    module.provides().forEach(descriptor::provides);
                                }));
                case ModulePackagesAttribute modulePackages ->
                        builder.with(ModulePackagesAttribute.of(modulePackages.packages()
                                        .stream()
                                        .filter(entry -> packages.contains(entry.name().stringValue()))
                                        .toList()));
                default -> builder.with(element);
            }
        };
    }

    private String relocate(String internalName) {
        for (Relocation relocation : relocations) {
            internalName = relocation.pattern().matcher(internalName).replaceAll(relocation.replacement());
        }
        return internalName;
    }

    /**
     * Every class name in a class file lives in a UTF-8 constant, so rewriting those constants relocates the class.
     * Indices stay the same, so the rest of the file is copied as is.
     */
    private byte[] relocateClass(byte[] bytes) {
        ByteBuffer in = ByteBuffer.wrap(bytes);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream(bytes.length + 256);
        DataOutputStream out = new DataOutputStream(buffer);
        try {
            out.write(bytes, 0, 10);
            int count = in.getShort(8) & 0xFFFF;
            in.position(10);
            for (int i = 1; i < count; i++) {
                int start = in.position();
                switch (in.get()) {
                    case PoolEntry.TAG_UTF8 -> {
                        int length = in.getShort() & 0xFFFF;
                        in.position(in.position() + length);
                        String value = new DataInputStream(new ByteArrayInputStream(bytes, start + 1,
                                length + 2)).readUTF();
                        out.writeByte(PoolEntry.TAG_UTF8);
                        out.writeUTF(relocate(value));
                        continue;
                    }
                    case PoolEntry.TAG_LONG, PoolEntry.TAG_DOUBLE -> {
                        in.position(start + 9);
                        i++;
                    }
                    case PoolEntry.TAG_INTEGER, PoolEntry.TAG_FLOAT, PoolEntry.TAG_FIELDREF, PoolEntry.TAG_METHODREF,
                            PoolEntry.TAG_INTERFACE_METHODREF, PoolEntry.TAG_NAME_AND_TYPE, PoolEntry.TAG_DYNAMIC,
                            PoolEntry.TAG_INVOKE_DYNAMIC -> in.position(start + 5);
                    case PoolEntry.TAG_CLASS, PoolEntry.TAG_STRING, PoolEntry.TAG_METHOD_TYPE, PoolEntry.TAG_MODULE,
                            PoolEntry.TAG_PACKAGE -> in.position(start + 3);
                    case PoolEntry.TAG_METHOD_HANDLE -> in.position(start + 4);
                    default -> throw new IllegalArgumentException("Unknown constant pool tag at " + start);
                }
                out.write(bytes, start, in.position() - start);
            }
            out.write(bytes, in.position(), bytes.length - in.position());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return buffer.toByteArray();
    }

    @FunctionalInterface
    private interface EntryConsumer {

        void accept(String name, byte[] bytes) throws IOException;

    }

    /**
     * Matches a package prefix in internal form wherever it starts a class name: at the start of a string, or after a
     * descriptor or signature delimiter.
     */
    private record Relocation(Pattern pattern, String replacement) {

        static Relocation of(String from, String to) {
            String prefix = from.replace('.', '/');
            return new Relocation(Pattern.compile("(?:^|(?<=[L;(\\[<>:+\\-*^]))" + Pattern.quote(prefix) + "(?=/|$)"),
                    Matcher.quoteReplacement(to.replace('.', '/')));
        }

    }

}
