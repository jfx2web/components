package luvsfx;

import java.util.*;
import luvs.CssRule;

/** Rules printed as a JavaFX stylesheet or as a web one. A web page contains only the modules its code reaches. */
public final class Sheet {
    final List<Rule> rules = new ArrayList<>();

    public static Sheet sheet(Rule[]... modules) {
        var s = new Sheet();
        for (var m : modules) s.rules.addAll(List.of(m));
        return s;
    }

    /** For Scene.getStylesheets() on the desktop. */
    public String fx() {
        var all = new ArrayList<CssRule>();
        for (var r : rules) r.fx(all);
        return text(all);
    }

    /** For a style element in the page. In a cascade layer, so that any rule of the page's own wins, as over a JavaFX theme. */
    public String web(Palette p) {
        var all = new ArrayList<CssRule>();
        for (var r : rules) r.web(all, p);
        return "@layer luvsfx {\n" + text(all) + "}\n";
    }

    /** The values behind the looked-up colours, for the element that carries the class root. */
    public static String root(Palette p) {
        var b = new StringBuilder("@layer luvsfx {\n.root {\n");
        for (var look : Look.values()) b.append("    ").append(look.property()).append(": ").append(p.value(look)).append(";\n");
        return b.append("    background-color: ").append(p.value(Look.BACKGROUND)).append(";\n    font: 12px \"Segoe UI\", system-ui, sans-serif;\n    line-height: 1.25;\n}\n}\n").toString();
    }

    private static String text(List<CssRule> rules) {
        var b = new StringBuilder();
        // toString: appended as a CharSequence, a rule would be written anew for each of its characters
        for (var r : rules) b.append(r.toString()).append('\n');
        return b.toString();
    }
}
