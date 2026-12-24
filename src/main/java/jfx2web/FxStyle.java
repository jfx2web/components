package jfx2web;

import org.teavm.jso.JSObject;

/**
 * setStyle: JavaFX CSS as web CSS, by the same rules as a stylesheet at build time ({@code luvsfx.FxCss}); web CSS
 * passes through. A declaration without a web form is named on the console. Only a page that calls setStyle carries this.
 */
final class FxStyle {
    private FxStyle() {}

    /**
     * The text of the style attribute. A button's own -fx-base also changes its colours under the mouse and pressed, which
     * a style attribute cannot say: such a style becomes a rule for this one element.
     */
    static String css(JSObject element, String style, boolean button) {
        if (!button || style == null || style.indexOf("-fx-base") < 0) {
            Dom.attr(element, "data-fx-own", null);
            return css(style);
        }
        var id = OWN.computeIfAbsent(style, s -> {
            var name = "s" + OWN.size();
            Js.addSheet(luvsfx.FxCss.own("[data-fx-own=\"" + name + "\"]", s, Theme.palette(), what -> System.err.println("setStyle: no web form for " + what)), true);
            return name;
        });
        Dom.attr(element, "data-fx-own", id);
        return "";
    }

    private static final java.util.Map<String, String> OWN = new java.util.HashMap<>();

    static String css(String style) {
        if (style == null) return "";
        if (style.indexOf("-fx-") < 0) return style;
        return luvsfx.FxCss.inline(style, Theme.palette(), what -> System.err.println("setStyle: no web form for " + what));
    }
}
