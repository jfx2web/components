package luvsfx;

import java.util.List;
import luvs.CssRule;

/**
 * A selector, in JavaFX's own form (".button:armed"), and its properties. {@code webForm} is the web selector, taken as
 * it is, where the web's elements differ; null means the translated JavaFX selector. A rule without a JavaFX selector
 * is for the web only.
 */
public record Rule(CharSequence selector, String webForm, Decl[] decls) {
    public static Rule rule(CharSequence selector, Decl... decls) {
        return new Rule(selector instanceof luvs.CssClass c ? c.getSelector() : selector, null, decls);
    }

    public static Rule rule(CharSequence selector, String webForm, Decl... decls) { return new Rule(selector, webForm, decls); }

    void fx(List<CssRule> rules) {
        if (selector == null) return;
        var out = new Out(selector);
        for (var d : decls) d.fx(out);
        out.addTo(rules);
    }

    void web(List<CssRule> rules, Palette p) {
        var out = new Out(webForm != null ? webForm : Selectors.web(selector.toString()));
        for (var d : decls) d.web(out, p);
        Layers.shadow(out, p, decls);
        out.addTo(rules);
    }
}
