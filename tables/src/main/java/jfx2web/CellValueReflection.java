package jfx2web;

import java.lang.reflect.Modifier;
import org.teavm.extension.spi.reflection.SimpleReflectionPolicy;

/**
 * Tells TeaVM, at build time, which methods {@link PropertyValueFactory} may call by name: the public getters and property
 * methods without parameters of the app's own classes. It is asked only when a page reflects, so other pages lose nothing.
 */
public class CellValueReflection extends SimpleReflectionPolicy {
    @Override
    protected void setup() {
        selectClasses(c -> !library(c.name())).reflectableMethods(m -> m.parameters().isEmpty() && !Modifier.isStatic(m.modifiers())
            && Modifier.isPublic(m.modifiers()) && (m.name().endsWith("Property") || m.name().startsWith("get") || m.name().startsWith("is")));
    }

    private static boolean library(String name) {
        return name.startsWith("java.") || name.startsWith("javafx.") || name.startsWith("com.sun.") || name.startsWith("jfx2web.") && !name.startsWith("jfx2web.demo.")
            || name.startsWith("org.teavm.") || name.startsWith("luv");
    }
}
