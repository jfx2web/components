package jfx2web;

import luvsfx.Rgba;

/** The texts Color.web takes: a name, #rgb(a), #rrggbb(aa) with #, 0x or nothing, rgb(), rgba(), hsl(), hsla(). */
final class ColorParser {
    private ColorParser() {}

    static Color parse(String text) {
        var s = text.trim().toLowerCase();
        if (s.equals("transparent")) return Color.TRANSPARENT;
        if (s.startsWith("#")) return hex(s.substring(1), text);
        if (s.startsWith("0x")) return hex(s.substring(2), text);
        if (s.startsWith("rgb") || s.startsWith("hsl")) return function(s, text);
        var named = ColorNames.rgb(s);
        return named >= 0 ? Color.hex(named) : hex(s, text);
    }

    private static Color hex(String h, String text) {
        for (var i = 0; i < h.length(); i++)
            if (Character.digit(h.charAt(i), 16) < 0) throw new IllegalArgumentException("not a colour: " + text);
        if (h.length() == 4) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2) + h.charAt(3) + h.charAt(3);
        return Color.of(Rgba.hex(h));
    }

    private static Color function(String s, String text) {
        var open = s.indexOf('(');
        if (open < 0 || !s.endsWith(")")) throw new IllegalArgumentException("not a colour: " + text);
        var parts = s.substring(open + 1, s.length() - 1).split(",");
        var alpha = parts.length > 3 ? share(parts[3], 1) : 1;
        if (s.startsWith("rgb")) return Color.color(share(parts[0], 255), share(parts[1], 255), share(parts[2], 255), alpha);
        double saturation = share(parts[1], 1), light = share(parts[2], 1);
        var v = light + saturation * Math.min(light, 1 - light);
        return Color.hsb(Double.parseDouble(parts[0].trim()), v == 0 ? 0 : 2 * (1 - light / v), v, alpha);
    }

    /** "50%" or a number out of {@code whole}. */
    private static double share(String part, double whole) {
        var p = part.trim();
        var v = p.endsWith("%") ? Double.parseDouble(p.substring(0, p.length() - 1)) / 100 : Double.parseDouble(p) / whole;
        return Math.max(0, Math.min(1, v));
    }
}
