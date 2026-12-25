package jfx2web.start;

import java.io.IOException;
import java.util.*;
import org.teavm.backend.javascript.TeaVMJavaScriptHost;
import org.teavm.model.*;
import org.teavm.model.emit.*;
import org.teavm.vm.spi.*;

/**
 * What an app needs from TeaVM besides our classes: its start (see {@link Launches}), files beside a class, and Locale.forLanguageTag, which TeaVM's class library lacks.
 * Found by TeaVM through META-INF/services: having jfx2web among the dependencies is enough.
 */
public class StartPlugin implements TeaVMPlugin {
    private static final String FILES = "jfx2web.start.Files";

    @Override
    public void install(TeaVMHost host) {
        alone(host.getClassLoader());
        var sheets = new Sheets(host.getClassLoader());
        var script = host.getExtension(TeaVMJavaScriptHost.class);
        if (script != null) {
            script.add(sheets);
            WaitingPlugin.install(host, script);
        }
        host.add((type, context) -> {
            sheets.named(type);
            var hierarchy = context.getHierarchy();
            if (type.getName().equals("java.lang.Class")) {
                call(type, "getResource(Ljava/lang/String;)Ljava/net/URL;", "url", hierarchy);
                call(type, "getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;", "stream", hierarchy);
            } else if (type.getName().equals("java.util.Locale")) call(type, "forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;", "locale", hierarchy);
            else if (type.getName().equals("java.util.Properties")) fill(type, "store(Ljava/io/Writer;Ljava/lang/String;)V", false, hierarchy);
            else if (type.getName().equals("java.nio.file.Files")) fill(type, "setAttribute(Ljava/nio/file/Path;Ljava/lang/String;Ljava/lang/Object;[Ljava/nio/file/LinkOption;)Ljava/nio/file/Path;", true, hierarchy);
            else if (type.getName().equals("java.lang.Runtime")) fill(type, "maxMemory()J", false, hierarchy);
            else Launches.in(type, hierarchy);
        });
    }

    /** OpenJFX and jfx2web have classes of the same names: with both, chance decides which one a page gets. */
    private static void alone(ClassLoader loader) {
        try {
            var places = new TreeSet<String>();
            for (var name : List.of("javafx/scene/Node.class", "javafx/scene/control/Control.class")) for (var url : Collections.list(loader.getResources(name))) places.add(url.toString().replaceAll("!?/javafx/.*", "").replaceAll("^jar:", ""));
            if (places.size() > 1) throw new IllegalStateException("OpenJFX and jfx2web are both on the class path of this page, and both have javafx.scene.Node. Keep one: in the profile for the web, exclude "
                + "org.openjfx:javafx-graphics, -controls, -fxml, -media and -web; javafx-base stays. Found in: " + String.join(", ", places));
        } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    /** A method that TeaVM's class lacks calls the one of the same name in JavaGaps, which takes the object first; one that is there stays. */
    private static void fill(ClassHolder type, String text, boolean fixed, ClassHierarchy hierarchy) {
        var method = MethodDescriptor.parse(text);
        if (type.getMethod(method) != null) return;
        var holder = new MethodHolder(method);
        holder.setLevel(AccessLevel.PUBLIC);
        if (fixed) holder.getModifiers().add(ElementModifier.STATIC);
        type.addMethod(holder);
        var out = ProgramEmitter.create(holder, hierarchy);
        var given = new java.util.ArrayList<ValueEmitter>();
        if (!fixed) given.add(out.var(0, ValueType.object(type.getName())));
        for (var i = 0; i < method.parameterCount(); i++) given.add(out.var(i + 1, method.parameterType(i)));
        var all = given.toArray(ValueEmitter[]::new);
        if (method.getResultType() == ValueType.VOID) {
            out.invoke("jfx2web.start.JavaGaps", method.getName(), all);
            out.exit();
        } else out.invoke("jfx2web.start.JavaGaps", method.getName(), method.getResultType(), all).returnValue();
    }

    /** The method of a class of Java's own calls ours. */
    private static void call(ClassHolder type, String text, String ours, ClassHierarchy hierarchy) {
        var method = MethodDescriptor.parse(text);
        var fixed = ours.equals("locale");
        var holder = type.getMethod(method);
        if (holder == null) {
            holder = new MethodHolder(method);
            holder.setLevel(AccessLevel.PUBLIC);
            if (fixed) holder.getModifiers().add(ElementModifier.STATIC);
            type.addMethod(holder);
        }
        holder.getModifiers().remove(ElementModifier.NATIVE);
        var out = ProgramEmitter.create(holder, hierarchy);
        var name = out.var(1, method.parameterType(0));
        (fixed ? out.invoke(FILES, ours, method.getResultType(), name) : out.invoke(FILES, ours, method.getResultType(), out.var(0, ValueType.object("java.lang.Class")), name)).returnValue();
    }
}
