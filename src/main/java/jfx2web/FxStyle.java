package jfx2web;

/**
 * The few JavaFX CSS declarations that setStyle translates into web CSS, one for one; any other -fx- declaration is
 * refused, so that nothing is silently without effect. Web CSS passes through unchanged.
 */
final class FxStyle {
    private FxStyle() {}

    static String css(String style) {
        if (style == null) return "";
        if (style.indexOf("-fx-") < 0) return style;
        var out = new StringBuilder();
        var bordered = false;
        for (var declaration : style.split(";")) {
            var colon = declaration.indexOf(':');
            var name = (colon < 0 ? declaration : declaration.substring(0, colon)).strip();
            var value = colon < 0 ? "" : declaration.substring(colon + 1).strip();
            if (name.isEmpty()) continue;
            if (!name.startsWith("-fx-")) out.append(name).append(':').append(value).append(';');
            else {
                var web = property(name);
                if (web == null) throw new IllegalArgumentException("setStyle takes web CSS here, not JavaFX CSS: " + declaration.strip());
                if (name.equals("-fx-border-color") && !bordered) {
                    out.append("border-style:solid;border-width:1px;");
                    bordered = true;
                }
                out.append(web).append(':').append(web.startsWith("padding") || web.endsWith("size") || web.endsWith("width") || web.endsWith("radius") ? pixels(value) : value).append(';');
            }
        }
        return out.toString();
    }

    private static String property(String name) {
        return switch (name) {
            case "-fx-background-color" -> "background";
            case "-fx-text-fill" -> "color";
            case "-fx-font-size" -> "font-size";
            case "-fx-font-family" -> "font-family";
            case "-fx-font-weight" -> "font-weight";
            case "-fx-font-style" -> "font-style";
            case "-fx-padding" -> "padding";
            case "-fx-border-color" -> "border-color";
            case "-fx-border-width" -> "border-width";
            case "-fx-border-radius", "-fx-background-radius" -> "border-radius";
            case "-fx-opacity" -> "opacity";
            case "-fx-cursor" -> "cursor";
            case "-fx-fill" -> "fill";
            case "-fx-stroke" -> "stroke";
            case "-fx-stroke-width" -> "stroke-width";
            default -> null;
        };
    }

    /** JavaFX's bare numbers are pixels. */
    private static String pixels(String value) {
        var out = new StringBuilder();
        for (var part : value.split(" ")) {
            if (part.isEmpty()) continue;
            var last = part.charAt(part.length() - 1);
            out.append(out.length() == 0 ? "" : " ").append(part);
            if ((last >= '0' && last <= '9' || last == '.') && !part.equals("0")) out.append("px");
        }
        return out.toString();
    }
}
