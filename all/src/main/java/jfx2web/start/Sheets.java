package jfx2web.start;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import jfx2web.css.*;
import org.teavm.backend.javascript.rendering.RenderingManager;
import org.teavm.model.*;
import org.teavm.model.instructions.StringConstantInstruction;
import org.teavm.vm.BuildTarget;
import org.teavm.vm.spi.RendererListener;

/**
 * JavaFX stylesheets that the code names, the app's own and those of its libraries: found on the class path, converted to web CSS and put beside
 * the page under the same path. A stylesheet whose name is put together only when the app runs is not found; convert it with jfx2web.css.FxCssFiles.
 */
final class Sheets implements RendererListener {
    private final ClassLoader loader;
    private final Set<String> found = new TreeSet<>();

    Sheets(ClassLoader loader) { this.loader = loader; }

    void named(ClassHolder type) {
        if (type.getName().startsWith("java")) return;
        for (var method : type.getMethods()) {
            if (method.getProgram() == null) continue;
            for (var block : method.getProgram().getBasicBlocks()) for (var at : block)
                if (at instanceof StringConstantInstruction text && text.getConstant().endsWith(".css")) named(type.getName(), text.getConstant());
        }
        for (var field : type.getFields()) if (field.getInitialValue() instanceof String text && text.endsWith(".css")) named(type.getName(), text);
    }

    /** With a slash from the top, otherwise beside the class; many apps leave the slash out and ask a class loader. */
    private void named(String type, String name) {
        var beside = type.substring(0, type.lastIndexOf('.') + 1).replace('.', '/');
        for (var path : name.startsWith("/") ? List.of(name.substring(1)) : List.of(beside + name, name))
            if (loader.getResource(path) != null) found.add(path);
    }

    @Override public void begin(RenderingManager context, BuildTarget target) {
        try {
            for (var path : found) write(path, target);
        } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    private void write(String path, BuildTarget target) throws IOException {
        var left = new int[1];
        String css;
        try (var in = loader.getResourceAsStream(path)) {
            css = FxCss.sheet(new String(in.readAllBytes(), StandardCharsets.UTF_8), Palette.MODENA, what -> {
                left[0]++;
                if (left[0] <= 5) System.out.println(path + ": no web form for " + (what.length() > 160 ? what.substring(0, 160) + " ..." : what).replaceAll("\\s+", " "));
            });
        }
        if (left[0] > 5) System.out.println(path + ": and " + (left[0] - 5) + " more");
        try (var out = target.createResource(path)) { out.write(css.getBytes(StandardCharsets.UTF_8)); }
    }

    @Override public void complete() { }
}
