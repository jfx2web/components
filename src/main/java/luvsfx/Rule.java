package luvsfx;

import java.util.List;
import luvs.CssRule;

/** A selector, in JavaFX's own form (".button:armed"), and its properties. */
public record Rule(CharSequence selector, Decl... decls) {
    public static Rule rule(CharSequence selector, Decl... decls) {
        return new Rule(selector instanceof luvs.CssClass c ? c.getSelector() : selector, decls);
    }

    void fx(List<CssRule> rules) {
        var out = new Out(selector);
        for (var d : decls) d.fx(out);
        out.addTo(rules);
    }

    void web(List<CssRule> rules, Palette p) {
        var out = new Out(Selectors.web(selector.toString()));
        for (var d : decls) d.web(out, p);
        Layers.shadow(out, p, decls);
        out.addTo(rules);
    }
}
