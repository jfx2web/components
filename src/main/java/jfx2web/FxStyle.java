package jfx2web;

/**
 * setStyle: JavaFX CSS as web CSS, by the same rules as a stylesheet at build time ({@code luvsfx.FxCss}); web CSS
 * passes through. A declaration without a web form is named on the console. Only a page that calls setStyle carries this.
 */
final class FxStyle {
    private FxStyle() {}

    static String css(String style) {
        if (style == null) return "";
        if (style.indexOf("-fx-") < 0) return style;
        return luvsfx.FxCss.inline(style, Theme.palette(), what -> System.err.println("setStyle: no web form for " + what));
    }
}
