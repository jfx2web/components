package luvsfx;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import luvs.CssPropertyFrag;
import luvs.CssRule;

/**
 * An app's own JavaFX CSS as web CSS: a stylesheet, or the declarations of a setStyle. What has no web form here is
 * handed to {@code unsupported} by name, with its value, and left out.
 */
public final class FxCss {
    private FxCss() {}

    public static String sheet(String css, Palette palette, Consumer<String> unsupported) {
        var out = new ArrayList<CssRule>();
        var text = uncommented(css);
        var from = 0;
        while (true) {
            var open = text.indexOf('{', from);
            if (open < 0) break;
            var close = text.indexOf('}', open);
            if (close < 0) close = text.length();
            var selector = text.substring(from, open).strip();
            from = close + 1;
            if (selector.startsWith("@")) {
                unsupported.accept(selector);
                continue;
            }
            var decls = declarations(text.substring(open + 1, close), selector, unsupported);
            new Rule(selector, Selectors.web(selector), decls).web(out, palette);
        }
        var b = new StringBuilder();
        for (var rule : out) b.append(rule.toString()).append('\n');
        return b.append(early(b.toString())).toString();
    }

    /**
     * The pictures that are the content of an element only under the mouse or pressed, loaded with the page. Loaded when they
     * are first needed, the element would be without content for a moment, shrink, and lose the click.
     */
    private static String early(String css) {
        var pictures = new LinkedHashSet<String>();
        for (var rule : css.split("}")) {
            var open = rule.indexOf('{');
            var content = rule.indexOf("content: url(");
            if (open < 0 || content < open || rule.lastIndexOf(":hover", open) < 0 && rule.lastIndexOf(":active", open) < 0) continue;
            pictures.add(rule.substring(content + 9, rule.indexOf(')', content) + 1));
        }
        return pictures.isEmpty() ? "" : ":root::after {\n    content: " + String.join(" ", pictures) + ";\n    position: absolute;\n    width: 0;\n    height: 0;\n    overflow: hidden;\n}\n";
    }

    /** The declarations of one button, under a selector of its own, with the colours that follow from its -fx-base under the mouse and pressed. */
    public static String own(String selector, String style, Palette palette, Consumer<String> unsupported) {
        var out = new ArrayList<CssRule>();
        var decls = declarations(uncommented(style), null, unsupported);
        new Rule(selector, selector, decls).web(out, palette);
        for (var decl : decls) if (decl instanceof FxDecls.Base base) {
            var own = palette.withBase(base.colour());
            new Rule(selector, selector + ":hover", new Decl[] { Fx.color(Look.HOVER_BASE) }).web(out, own);
            new Rule(selector, selector + ":active", new Decl[] { Fx.color(Look.PRESSED_BASE) }).web(out, own);
        }
        var b = new StringBuilder();
        for (var rule : out) b.append(rule.toString()).append('\n');
        return b.toString();
    }

    /** The declarations of one element, as the text of its style attribute. */
    public static String inline(String style, Palette palette, Consumer<String> unsupported) {
        var out = new Out("x");
        var decls = declarations(uncommented(style), null, unsupported);
        for (var d : decls) d.web(out, palette);
        Layers.shadow(out, palette, decls);
        var b = new StringBuilder();
        for (var property : out.latest.entrySet()) b.append(property.getKey()).append(':').append(property.getValue()).append(';');
        for (var part : out.parts) unsupported.accept("(in setStyle) " + part);
        return b.toString();
    }

    private static Decl[] declarations(String block, String selector, Consumer<String> unsupported) {
        var all = new ArrayList<Decl>();
        var read = new LinkedHashMap<String, String>();
        for (var declaration : FxValues.split(block, ';')) {
            var colon = declaration.indexOf(':');
            if (colon < 0) { unsupported.accept(selector == null ? declaration : selector + " { " + declaration + " }"); continue; }
            var property = declaration.substring(0, colon).strip().toLowerCase();
            read.remove(property);
            read.put(property, declaration.substring(colon + 1).replace("!important", "").strip());
        }
        FxBlock.settle(read);
        for (var each : read.entrySet()) {
            String name = each.getKey(), value = each.getValue();
            var where = selector == null ? name + ": " + value : selector + " { " + name + ": " + value + " }";
            try {
                var translated = FxDecls.of(name, value);
                if (translated == null) unsupported.accept(where);
                else all.addAll(translated);
            } catch (RuntimeException unreadable) {
                unsupported.accept(where + " (" + unreadable.getMessage() + ")");
            }
        }
        return all.toArray(Decl[]::new);
    }

    private static String uncommented(String css) {
        var b = new StringBuilder();
        var from = 0;
        while (true) {
            var open = css.indexOf("/*", from);
            if (open < 0) return b.append(css.substring(from)).toString();
            b.append(css, from, open);
            var close = css.indexOf("*/", open + 2);
            if (close < 0) return b.toString();
            from = close + 2;
        }
    }
}
