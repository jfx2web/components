import java.io.IOException;
import java.lang.classfile.*;
import java.lang.classfile.attribute.*;
import java.lang.constant.*;
import java.lang.reflect.AccessFlag;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/**
 * Complete.java folder-of-OpenJFX's-jars classes-folder: the last step of the build. It gives our compiled classes every public or protected member of JavaFX's that
 * they lack, and adds the classes we do not have. Each throws when it is called and is marked deprecated, so that the compiler and the IDE name the place that uses it.
 * Before that it makes sure that whatever only we have in JavaFX's classes is named web_: an app's own draw() or render() must never meet ours.
 */
public final class Complete {
    private static final ClassFile FILE = ClassFile.of();
    private static final ClassDesc GAP = ClassDesc.of("jfx2web.NotHere"), FAILURE = ClassDesc.of("java.lang.UnsupportedOperationException");
    static final Map<String, ClassModel> real = new TreeMap<>(), ours = new HashMap<>();
    private static int members, classes, bridges;

    public static void main(String[] args) throws Exception {
        var folder = Path.of(args[1]);
        for (var jar : Path.of(args[0]).toFile().listFiles((f, name) -> name.endsWith(".jar"))) try (var zip = new ZipFile(jar)) {
            for (var entry : Collections.list(zip.entries())) if (entry.getName().matches("javafx/.*\\.class")) real.put(entry.getName().replace(".class", ""), FILE.parse(zip.getInputStream(entry).readAllBytes()));
        }
        real.values().removeIf(type -> !shown(type));
        try (var all = Files.walk(folder)) {
            for (var file : all.filter(f -> f.toString().endsWith(".class")).toList()) ours.put(folder.relativize(file).toString().replace('\\', '/').replace(".class", ""), FILE.parse(Files.readAllBytes(file)));
        }
        unmarked();
        for (var entry : real.entrySet()) {
            var mine = ours.get(entry.getKey());
            var file = folder.resolve(entry.getKey() + ".class");
            known = parameters(mine == null ? entry.getValue() : mine);
            if (mine == null) {
                Files.createDirectories(file.getParent());
                Files.write(file, hollow(entry.getValue()));
                classes++;
            } else Files.write(file, completed(mine, entry.getValue()));
        }
        System.out.println(members + " members added to classes we have, " + bridges + " more that call ours, " + classes + " classes added");
    }

    private static void unmarked() {
        var seen = new TreeSet<String>();
        for (var name : real.keySet()) if (ours.containsKey(name) && !real.get(name).flags().has(AccessFlag.FINAL) && !ours.get(name).flags().has(AccessFlag.FINAL)) { // what nobody can extend cannot meet anything
            seen.add(name);
            for (var above : all(ours.get(name), ours)) if (above.startsWith("jfx2web/")) seen.add(above);
        }
        var bad = new ArrayList<String>();
        for (var name : seen) for (var m : ours.get(name).methods()) {
            var text = m.methodName().stringValue();
            if (m.flags().has(AccessFlag.PRIVATE) || m.flags().has(AccessFlag.SYNTHETIC) || text.startsWith("<") || text.startsWith("web_") || ours.get(name).flags().has(AccessFlag.ENUM) && text.matches("values|valueOf")) continue;
            var theirs = real.keySet().stream().filter(t -> ours.containsKey(t) && (t.equals(name) || all(ours.get(t), ours).contains(name))).anyMatch(t -> knows(real.get(t), text, m.methodTypeSymbol().parameterCount()));
            if (!theirs && all(ours.get(name), ours).stream().noneMatch(t -> !ours.containsKey(t) && java(t, m))) bad.add(name.replace('/', '.') + "." + text);
        }
        if (bad.isEmpty()) return;
        System.err.println("Not JavaFX's and not named web_, so an app's own method of this name could meet it:\n  " + String.join("\n  ", bad));
        System.exit(1);
    }

    private static boolean knows(ClassModel type, String name, int parameters) {
        if (type == null) return false;
        for (var m : type.methods()) if (m.methodName().equalsString(name) && m.methodTypeSymbol().parameterCount() == parameters) return true;
        for (var above : above(type)) {
            if (real.containsKey(above) ? knows(real.get(above), name, parameters) : above.startsWith("java/") && javaKnows(above, name, parameters)) return true;
        }
        return false;
    }

    private static boolean javaKnows(String type, String name, int parameters) {
        try { return Arrays.stream(Class.forName(type.replace('/', '.')).getMethods()).anyMatch(m -> m.getName().equals(name) && m.getParameterCount() == parameters); } catch (ClassNotFoundException none) { return false; }
    }

    /** Public, and so is every class around it. */
    private static boolean shown(ClassModel type) {
        var inner = type.findAttribute(Attributes.innerClasses()).stream().flatMap(a -> a.classes().stream()).filter(i -> i.innerClass().asInternalName().equals(type.thisClass().asInternalName())).findFirst();
        if (inner.isEmpty()) return type.flags().has(AccessFlag.PUBLIC);
        return inner.get().innerName().isPresent() && open(inner.get().flags()) && inner.get().outerClass().map(o -> real.get(o.asInternalName())).filter(Complete::shown).isPresent();
    }

    private static boolean open(Set<AccessFlag> flags) { return (flags.contains(AccessFlag.PUBLIC) || flags.contains(AccessFlag.PROTECTED)) && !flags.contains(AccessFlag.SYNTHETIC); }

    private static byte[] completed(ClassModel mine, ClassModel type) {
        var faces = missingFaces(mine, type);
        var signature = faces.isEmpty() ? null : signed(mine, type, faces);
        ClassTransform keep = (to, part) -> { if (faces.isEmpty() || !(part instanceof Interfaces) && !(part instanceof SignatureAttribute)) to.with(part); };
        return FILE.transformClass(mine, keep.andThen(ClassTransform.endHandler(to -> {
            if (!faces.isEmpty()) {
                var all = new ArrayList<>(mine.interfaces().stream().map(i -> i.asSymbol()).toList());
                faces.forEach(f -> all.add(ClassDesc.ofInternalName(f)));
                to.withInterfaceSymbols(all);
                to.with(SignatureAttribute.of(signature));
            }
            for (var m : type.methods()) if (open(m.flags().flags()) && !has(mine, m)) {
                var longer = longer(mine, m);
                if (longer == null) add(to, type, m); else bridge(to, mine, m, longer);
                if (longer == null) members++; else bridges++;
            }
            for (var f : type.fields()) if (open(f.flags().flags()) && !hasField(mine, f.fieldName().stringValue())) {
                field(to, f);
                members++;
            }
        })));
    }

    /** The interfaces that JavaFX's class has and ours has not, here or above: Styleable, EventTarget, Skinnable. Their methods come with the missing members. */
    private static List<String> missingFaces(ClassModel mine, ClassModel type) {
        if (type.flags().has(AccessFlag.INTERFACE)) return List.of();
        var have = all(mine, ours);
        var all = new ArrayList<String>();
        for (var i : type.interfaces()) {
            var name = i.asInternalName();
            if (!have.contains(name) && (real.containsKey(name) || name.matches("javafx/(beans|collections|event|util)/.*"))) all.add(name);
        }
        return all;
    }

    /** Our class's generic form with those interfaces in it: the compiler reads this and not the plain list. */
    private static ClassSignature signed(ClassModel mine, ClassModel type, List<String> faces) {
        var now = mine.findAttribute(Attributes.signature()).map(SignatureAttribute::asClassSignature).orElseGet(() -> ClassSignature.of(plain(mine.superclass().orElseThrow().asSymbol()), mine.interfaces().stream().map(i -> plain(i.asSymbol())).toArray(Signature.ClassTypeSig[]::new)));
        var theirs = type.findAttribute(Attributes.signature()).map(SignatureAttribute::asClassSignature).map(ClassSignature::superinterfaceSignatures).orElse(List.of());
        var all = new ArrayList<>(now.superinterfaceSignatures());
        for (var face : faces) all.add(theirs.stream().filter(t -> t.classDesc().equals(ClassDesc.ofInternalName(face)) && VARIABLE.matcher(t.signatureString()).results().allMatch(v -> known.contains(v.group(1)))).findFirst().orElse(plain(ClassDesc.ofInternalName(face))));
        return ClassSignature.of(now.typeParameters(), now.superclassSignature(), all.toArray(Signature.ClassTypeSig[]::new));
    }

    private static Signature.ClassTypeSig plain(ClassDesc type) { return Signature.ClassTypeSig.of(type); }

    /** Ours with "..." at the end: we have HBox(Node...), which is enough for HBox() as long as nothing else has that form. */
    private static MethodModel longer(ClassModel mine, MethodModel wanted) {
        var given = wanted.methodTypeSymbol().parameterList();
        for (var m : mine.methods()) {
            var takes = m.methodTypeSymbol().parameterList();
            if (m.flags().has(AccessFlag.VARARGS) && m.methodName().equalsString(wanted.methodName().stringValue()) && takes.size() == given.size() + 1 && takes.subList(0, given.size()).equals(given)
                && m.flags().has(AccessFlag.STATIC) == wanted.flags().has(AccessFlag.STATIC) && m.methodTypeSymbol().returnType().equals(wanted.methodTypeSymbol().returnType())) return m;
        }
        return null;
    }

    private static void bridge(ClassBuilder to, ClassModel mine, MethodModel m, MethodModel longer) {
        var fixed = m.flags().has(AccessFlag.STATIC);
        to.withMethod(m.methodName().stringValue(), m.methodTypeSymbol(), m.flags().flagsMask(), method -> {
            signature(m).ifPresent(method::with);
            method.withCode(code -> {
                if (!fixed) code.aload(0);
                var slot = fixed ? 0 : 1;
                for (var p : m.methodTypeSymbol().parameterList()) {
                    var kind = TypeKind.from(p);
                    code.loadLocal(kind, slot);
                    slot += kind.slotSize();
                }
                var one = longer.methodTypeSymbol().parameterList().getLast().componentType();
                if (one.isPrimitive()) code.iconst_0().newarray(TypeKind.from(one)); else code.iconst_0().anewarray(one);
                var type = mine.thisClass().asSymbol();
                if (m.methodName().equalsString("<init>")) code.invokespecial(type, "<init>", longer.methodTypeSymbol());
                else if (fixed) code.invokestatic(type, m.methodName().stringValue(), longer.methodTypeSymbol());
                else code.invokevirtual(type, m.methodName().stringValue(), longer.methodTypeSymbol());
                code.return_(TypeKind.from(m.methodTypeSymbol().returnType()));
            });
        });
    }

    /** Here or above, up to Object: what is inherited works and must not be hidden. */
    private static boolean has(ClassModel at, MethodModel wanted) {
        var name = wanted.methodName().stringValue();
        for (var m : at.methods()) if (m.methodName().equalsString(name) && m.methodTypeSymbol().parameterList().equals(wanted.methodTypeSymbol().parameterList())) return true;
        if (name.equals("<init>")) return false;
        for (var above : above(at)) {
            if (ours.containsKey(above) ? has(ours.get(above), wanted) : java(above, wanted)) return true;
        }
        return false;
    }

    private static boolean java(String type, MethodModel wanted) {
        try {
            for (var c = Class.forName(type.replace('/', '.'), false, Complete.class.getClassLoader()); c != null; c = c.getSuperclass()) for (var m : c.isInterface() ? c.getMethods() : c.getDeclaredMethods())
                if (m.getName().equals(wanted.methodName().stringValue()) && Arrays.stream(m.getParameterTypes()).map(Class::descriptorString).toList().equals(wanted.methodTypeSymbol().parameterList().stream().map(ClassDesc::descriptorString).toList())) return true;
        } catch (ClassNotFoundException | LinkageError none) { }
        return false;
    }

    private static boolean hasField(ClassModel at, String name) {
        return at != null && (at.fields().stream().anyMatch(f -> f.fieldName().equalsString(name)) || above(at).stream().anyMatch(a -> hasField(ours.get(a), name)));
    }

    private static Set<String> all(ClassModel type, Map<String, ClassModel> known) {
        var all = new TreeSet<String>();
        if (type != null) for (var one : above(type)) if (all.add(one)) all.addAll(all(known.get(one), known));
        return all;
    }

    private static List<String> above(ClassModel at) {
        var all = new ArrayList<String>();
        at.superclass().ifPresent(s -> all.add(s.asInternalName()));
        at.interfaces().forEach(i -> all.add(i.asInternalName()));
        return all;
    }

    private static void add(ClassBuilder to, ClassModel type, MethodModel m) {
        var face = type.flags().has(AccessFlag.INTERFACE);
        var flags = m.flags().flagsMask() & ~(ClassFile.ACC_ABSTRACT | ClassFile.ACC_NATIVE | ClassFile.ACC_SYNCHRONIZED);
        to.withMethod(m.methodName().stringValue(), m.methodTypeSymbol(), flags, method -> {
            signature(m).ifPresent(method::with);
            m.findAttribute(Attributes.exceptions()).ifPresent(e -> method.with(ExceptionsAttribute.ofSymbols(e.exceptions().stream().map(c -> c.asSymbol()).toList())));
            mark(method);
            var name = type.thisClass().asInternalName().replace('/', '.').replace('$', '.') + (m.methodName().equalsString("<init>") ? "" : "." + m.methodName().stringValue());
            method.withCode(code -> code.ldc(name).invokestatic(GAP, "yet", MethodTypeDesc.of(FAILURE, ConstantDescs.CD_String)).athrow());
        });
    }

    /** Its generic form, when the class it goes into has the type parameters that it names. */
    private static Optional<SignatureAttribute> signature(AttributedElement of) {
        return of.findAttribute(Attributes.signature()).map(s -> s.signature().stringValue()).filter(text -> of instanceof ClassModel || VARIABLE.matcher(text).results().allMatch(v -> known.contains(v.group(1)) || text.contains("<" + v.group(1) + ":") || text.contains(";" + v.group(1) + ":")))
            .map(text -> SignatureAttribute.of(java.lang.classfile.constantpool.ConstantPoolBuilder.of().utf8Entry(text)));
    }

    private static final java.util.regex.Pattern VARIABLE = java.util.regex.Pattern.compile("(?<=[;(<*+\\-\\[)>^:]|^)T(\\w+);"), PARAMETER = java.util.regex.Pattern.compile("[<;](\\w+):");
    private static Set<String> known = Set.of();

    private static Set<String> parameters(ClassModel type) {
        var text = type.findAttribute(Attributes.signature()).map(s -> s.signature().stringValue()).orElse("");
        return text.startsWith("<") ? new LinkedHashSet<>(PARAMETER.matcher(text).results().map(m -> m.group(1)).toList()) : Set.of();
    }

    private static void mark(MethodBuilder method) {
        method.with(DeprecatedAttribute.of());
        method.with(RuntimeVisibleAnnotationsAttribute.of(java.lang.classfile.Annotation.of(ClassDesc.of("java.lang.Deprecated"))));
    }

    private static void field(ClassBuilder to, FieldModel f) {
        to.withField(f.fieldName().stringValue(), f.fieldTypeSymbol(), field -> {
            field.withFlags(f.flags().flagsMask());
            signature(f).ifPresent(field::with);
            f.findAttribute(Attributes.constantValue()).ifPresent(field::with);
            field.with(DeprecatedAttribute.of());
        });
    }

    /** A class we do not have: its name, what it extends, and its members that throw. An enum and an annotation stay as they are, there is nothing in them. */
    private static byte[] hollow(ClassModel type) throws IOException {
        if (type.flags().has(AccessFlag.ENUM) || type.flags().has(AccessFlag.ANNOTATION)) return FILE.transformClass(type, ClassTransform.ACCEPT_ALL);
        return FILE.build(type.thisClass().asSymbol(), to -> {
            to.withFlags(type.flags().flagsMask());
            to.withVersion(ClassFile.JAVA_21_VERSION, 0);
            to.withSuperclass(ClassDesc.ofInternalName(parent(type)));
            to.withInterfaceSymbols(type.interfaces().stream().map(i -> i.asInternalName()).filter(i -> real.containsKey(i) || i.startsWith("java")).map(ClassDesc::ofInternalName).toList());
            if (type.superclass().map(s -> s.asInternalName().equals(parent(type))).orElse(true) && type.interfaces().stream().allMatch(i -> real.containsKey(i.asInternalName()) || i.asInternalName().startsWith("java"))) signature(type).ifPresent(to::with);
            type.findAttribute(Attributes.innerClasses()).ifPresent(i -> to.with(InnerClassesAttribute.of(i.classes().stream().filter(c -> real.containsKey(c.innerClass().asInternalName())).map(c -> InnerClassInfo.of(c.innerClass().asSymbol(), c.outerClass().map(o -> o.asSymbol()), c.innerName().map(n -> n.stringValue()), c.flagsMask())).toList())));
            for (var m : type.methods()) {
                if (!open(m.flags().flags())) continue;
                if (m.flags().has(AccessFlag.ABSTRACT)) to.withMethod(m.methodName().stringValue(), m.methodTypeSymbol(), m.flags().flagsMask(), method -> signature(m).ifPresent(method::with));
                else add(to, type, m);
            }
            for (var f : type.fields()) if (open(f.flags().flags())) field(to, f);
        });
    }

    /** The next class above that an app may know. */
    private static String parent(ClassModel type) {
        var name = type.superclass().map(s -> s.asInternalName()).orElse("java/lang/Object");
        return name.startsWith("java/") || real.containsKey(name) || name.matches("javafx/(beans|collections|event|util)/.*") ? name : "java/lang/Object";
    }
}
