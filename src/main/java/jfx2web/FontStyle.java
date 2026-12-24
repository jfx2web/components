package jfx2web;

/** The font in a JavaFX style: -fx-font-size, -fx-font-family, -fx-font-weight and -fx-font-style over the font there is. */
final class FontStyle {
    private FontStyle() {}

    static Font of(String style, Font from) {
        var family = value(style, "-fx-font-family");
        var size = value(style, "-fx-font-size");
        var weight = value(style, "-fx-font-weight");
        var posture = value(style, "-fx-font-style");
        if (family == null && size == null && weight == null && posture == null) return null;
        return Font.font(family == null ? from.family : family.replace("\"", "").replace("'", ""), weight == null ? from.weight : weight(weight),
            posture == null ? from.posture : posture.equals("normal") ? FontPosture.REGULAR : FontPosture.ITALIC, size == null ? from.size : size(size, from.size));
    }

    private static String value(String style, String name) {
        var at = style.lastIndexOf(name);
        if (at < 0) return null;
        var from = style.indexOf(':', at);
        var to = style.indexOf(';', at);
        return from < 0 ? null : style.substring(from + 1, to < 0 ? style.length() : to).trim();
    }

    private static FontWeight weight(String value) {
        if (value.equalsIgnoreCase("bold")) return FontWeight.BOLD;
        for (var each : FontWeight.values()) if (value.equals(String.valueOf(each.weight))) return each;
        return FontWeight.NORMAL;
    }

    private static double size(String value, double now) {
        var end = value.length();
        while (end > 0 && !Character.isDigit(value.charAt(end - 1)) && value.charAt(end - 1) != '.') end--;
        var number = Double.parseDouble(value.substring(0, end));
        return switch (value.substring(end)) {
            case "em" -> number * now;
            case "%" -> number * now / 100;
            case "pt" -> number * 4 / 3;
            default -> number;
        };
    }
}
