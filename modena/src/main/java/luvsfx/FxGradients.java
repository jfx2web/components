package luvsfx;

/** JavaFX's gradient syntax as a web gradient. */
final class FxGradients {
    private FxGradients() {}

    static Paint parse(String v) {
        var radial = v.toLowerCase().startsWith("radial");
        var parts = FxValues.arguments(v);
        var direction = radial ? "circle" : "to bottom";
        var first = 0;
        String at = null, radius = null;
        if (!radial) {
            var head = parts.get(0);
            if (head.startsWith("to ")) { direction = head; first = 1; }
            else if (head.startsWith("from ")) { direction = line(head); first = 1; }
        } else {
            while (first < parts.size()) {
                var p = parts.get(first);
                if (p.startsWith("center ")) at = p.substring(7);
                else if (p.startsWith("radius ")) radius = p.substring(7);
                else if (!p.startsWith("focus-") && !p.equals("repeat") && !p.equals("reflect")) break;
                first++;
            }
            direction = (radius == null ? "farthest-corner" : "closest-side") + (at == null ? "" : " at " + FxValues.lengths(at));
        }
        while (first < parts.size() && (parts.get(first).equals("repeat") || parts.get(first).equals("reflect"))) first++;
        var web = new StringBuilder(radial ? "radial-gradient(" : "linear-gradient(").append(direction);
        var stops = new StringBuilder();
        for (var i = first; i < parts.size(); i++) {
            var words = FxValues.split(parts.get(i), ' ');
            var colour = words.get(0);
            stops.append(", ").append(FxValues.paint(colour).web(Palette.MODENA));
            if (words.size() > 1) stops.append(' ').append(FxValues.length(words.get(1)));
        }
        return new CssText(web.append(stops).append(')').toString());
    }

    /** "from 0% 0% to 0% 100%" as an angle; lengths without a percentage count as the direction only. */
    private static String line(String head) {
        var w = FxValues.split(head, ' ');
        double x = FxValues.number(w.get(4)) - FxValues.number(w.get(1)), y = FxValues.number(w.get(5)) - FxValues.number(w.get(2));
        return Num.of(Math.round(Math.toDegrees(Math.atan2(x, -y)))) + "deg";
    }
}
