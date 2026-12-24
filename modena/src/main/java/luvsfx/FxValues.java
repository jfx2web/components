package luvsfx;

import java.util.ArrayList;
import java.util.List;

/** Reads the values of JavaFX CSS: lists, lengths and paints. A value it cannot read is an IllegalArgumentException. */
final class FxValues {
    private FxValues() {}

    /** Cut at this separator where no bracket is open; a space separator takes any run of white space. */
    static List<String> split(String value, char separator) {
        var all = new ArrayList<String>();
        var depth = 0;
        var quote = 0;
        var from = 0;
        for (var i = 0; i <= value.length(); i++) {
            var c = i < value.length() ? value.charAt(i) : separator;
            if (quote != 0) {
                if (c == quote) quote = 0;
                else if (i < value.length()) continue;
            } else if (c == '"' || c == '\'') quote = c;
            if (c == '(') depth++;
            else if (c == ')') depth--;
            else if (depth == 0 && (c == separator || separator == ' ' && Character.isWhitespace(c)) || i == value.length()) {
                var part = value.substring(from, i).strip();
                if (!part.isEmpty()) all.add(part);
                from = i + 1;
            }
        }
        return all;
    }

    /** A length as web CSS: a bare number is pixels. */
    static String length(String v) {
        var last = v.charAt(v.length() - 1);
        return (Character.isDigit(last) || last == '.') && number(v) != 0 ? v + "px" : v;
    }

    static String lengths(String value) {
        var out = new StringBuilder();
        for (var part : split(value, ' ')) out.append(out.isEmpty() ? "" : " ").append(length(part));
        return out.toString();
    }

    static double number(String v) {
        var end = v.length();
        while (end > 0 && !Character.isDigit(v.charAt(end - 1)) && v.charAt(end - 1) != '.') end--;
        return Double.parseDouble(v.substring(0, end));
    }

    /** One box of -fx-background-insets or -fx-background-radius: one, two or four numbers. */
    static Box box(String v) {
        var n = split(v, ' ').stream().mapToDouble(FxValues::number).toArray();
        return switch (n.length) {
            case 1 -> Box.box(n[0]);
            case 2 -> Box.box(n[0], n[1], n[0], n[1]);
            case 3 -> Box.box(n[0], n[1], n[2], n[1]);
            default -> Box.box(n[0], n[1], n[2], n[3]);
        };
    }

    static Box[] boxes(String value) { return split(value, ',').stream().map(FxValues::box).toArray(Box[]::new); }

    static Paint paint(String value) {
        var v = value.strip();
        var lower = v.toLowerCase();
        if (lower.startsWith("#")) return Rgba.hex(v);
        if (lower.equals("transparent")) return new Rgba(0, 0, 0, 0);
        if (lower.startsWith("rgb")) return rgb(arguments(v));
        if (lower.startsWith("hsb")) {
            var a = arguments(v);
            return Rgba.hsb(number(a.get(0)), share(a.get(1)), share(a.get(2)), a.size() > 3 ? share(a.get(3)) : 1);
        }
        if (lower.startsWith("derive(")) {
            var a = arguments(v);
            return Fx.derive(paint(a.get(0)), number(a.get(1)) / 100);
        }
        if (lower.startsWith("linear-gradient(") || lower.startsWith("radial-gradient(")) return FxGradients.parse(v);
        if (lower.startsWith("-")) return looked(lower);
        var named = FxColorNames.hex(lower);
        if (named != null) return Rgba.hex(named);
        throw new IllegalArgumentException("not a paint this can read: " + v);
    }

    /** One of modena's looked-up colours, or a name the stylesheet defines itself. */
    private static Paint looked(String name) {
        for (var look : Look.values()) if (look.fx().equals(name)) return look;
        return new LookedUp(name);
    }

    static List<String> arguments(String call) { return split(call.substring(call.indexOf('(') + 1, call.lastIndexOf(')')), ','); }

    private static Rgba rgb(List<String> a) {
        var alpha = a.size() > 3 ? share(a.get(3)) : 1;
        return new Rgba(channel(a.get(0)), channel(a.get(1)), channel(a.get(2)), alpha);
    }

    private static double channel(String v) { return Math.min(1, v.endsWith("%") ? number(v) / 100 : number(v) / 255); }
    private static double share(String v) { return v.endsWith("%") ? number(v) / 100 : number(v); }
}
