package luvsfx;

import static luvsfx.Fx.only_web;

import java.util.List;

/** The declarations that draw pictures and shadows. */
final class FxImages {
    private FxImages() {}

    static Decl images(String value) { return only_web("background-image", FxDecls.upended(value)); }

    /** A region's graphic is the image before its text. */
    static void graphic(String value, List<Decl> out) { out.add(new Before(value)); }

    record Before(String image) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-graphic", image); }
        @Override public void web(Out out, Palette p) { out.part("::before", "content", image); }
    }

    /** -fx-shape: its bounds are read from the path, which takes the absolute commands M, L, H, V, C, Q and Z. */
    static Decl shape(String value) {
        var path = value.replace("\"", "").strip();
        double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        var command = 'M';
        var x = true;
        var number = new StringBuilder();
        for (var i = 0; i <= path.length(); i++) {
            var c = i < path.length() ? path.charAt(i) : ' ';
            if (Character.isDigit(c) || c == '.' || c == '-' && number.isEmpty()) { number.append(c); continue; }
            if (!number.isEmpty()) {
                var v = Double.parseDouble(number.toString());
                number.setLength(0);
                var across = command == 'H' || command != 'V' && x;
                if (across) { left = Math.min(left, v); right = Math.max(right, v); }
                else { top = Math.min(top, v); bottom = Math.max(bottom, v); }
                if (command != 'H' && command != 'V') x = !x;
            }
            if (c == '-') number.append(c);
            else if (Character.isLetter(c)) {
                if ("MLHVCQZ".indexOf(c) < 0) throw new IllegalArgumentException("path command " + c + " is not read here");
                command = c;
                x = true;
            }
        }
        return Fx.shape(path, left, top, right - left, bottom - top);
    }

    /** dropshadow(blur-type, colour, radius, spread, x, y) and innershadow(...), the two effects stylesheets use. */
    static void effect(String value, List<Decl> out) {
        var lower = value.strip().toLowerCase();
        if (lower.equals("null") || lower.equals("none")) { out.add(only_web("filter", "none")); return; }
        var a = FxValues.arguments(value);
        var colour = FxValues.paint(a.get(1)).web(Palette.MODENA);
        var radius = FxValues.number(a.get(2));
        var shadow = Num.px(FxValues.number(a.get(4))) + " " + Num.px(FxValues.number(a.get(5))) + " " + Num.px(radius) + " ";
        if (lower.startsWith("dropshadow")) out.add(only_web("filter", "drop-shadow(" + shadow + colour + ")"));
        else if (lower.startsWith("innershadow")) out.add(only_web("box-shadow", "inset " + shadow + colour));
        else throw new IllegalArgumentException("an effect is dropshadow or innershadow: " + value);
    }
}
