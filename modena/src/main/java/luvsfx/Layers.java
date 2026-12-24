package luvsfx;

/**
 * JavaFX paints a background as layers, each with its own insets and radius, the first at the bottom. On the web the
 * layers are background images, the first on top, sized by their insets; what lies outside the box (a focus glow, the
 * highlight under a button) is a box shadow.
 */
final class Layers {
    private Layers() {}

    record Colors(Paint... paints) implements Decl {
        @Override public void fx(Out out) {
            var b = new StringBuilder();
            for (var paint : paints) b.append(b.isEmpty() ? "" : ", ").append(paint.fx());
            out.set("-fx-background-color", b.toString());
        }

        @Override public void web(Out out, Palette p) {
            var b = new StringBuilder();
            for (var i = paints.length - 1; i >= 0; i--) b.append(b.isEmpty() ? "" : ", ").append(paints[i].image(p));
            out.set("background-image", b.isEmpty() ? "none" : b.toString());
            out.set("background-repeat", "no-repeat");
            out.set("background-color", "transparent");
        }
    }

    record Insets(Box... boxes) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-background-insets", list(boxes)); }

        @Override public void web(Out out, Palette p) {
            StringBuilder at = new StringBuilder(), size = new StringBuilder();
            for (var i = boxes.length - 1; i >= 0; i--) {
                var x = boxes[i];
                at.append(at.isEmpty() ? "" : ", ").append(Num.px(in(x.left()))).append(' ').append(Num.px(in(x.top())));
                size.append(size.isEmpty() ? "" : ", ").append(less(in(x.left()) + in(x.right()))).append(' ').append(less(in(x.top()) + in(x.bottom())));
            }
            out.set("background-position", at.toString());
            out.set("background-size", size.toString());
        }

        private static double in(double v) { return Math.max(0, v); }
        private static String less(double v) { return v == 0 ? "100%" : "calc(100% - " + Num.px(v) + ")"; }
    }

    /** The web box has one radius: the first layer's, which is the outermost in modena. */
    record Radius(Box... boxes) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-background-radius", list(boxes)); }
        @Override public void web(Out out, Palette p) { out.set("border-radius", boxes[0].px()); }
    }

    /** The border: one colour from the edge to where the next layer begins. Drawn once more as an inner shadow, which has round inner corners; a background image has not. */
    private static void ring(StringBuilder b, Palette p, Paint[] paints, Box[] boxes) {
        for (var i = 0; i + 1 < Math.min(paints.length, boxes.length); i++) {
            Box edge = boxes[i], next = boxes[i + 1];
            if (paints[i].gradient() || !edge.same() || edge.top() > 0 || edge.top() < -1 || !next.same() || next.top() <= 0) continue;
            b.append(b.isEmpty() ? "" : ", ").append("inset 0 0 0 ").append(Num.px(next.top())).append(' ').append(paints[i].web(p));
            return;
        }
    }

    static String list(Box... boxes) {
        var b = new StringBuilder();
        for (var x : boxes) b.append(b.isEmpty() ? "" : ", ").append(x.fx());
        return b.toString();
    }

    /** The parts of the layers outside the box, when a rule gives both the colours and the insets. */
    static void shadow(Out out, Palette p, Decl... decls) {
        Colors colors = null;
        Insets insets = null;
        for (var each : decls) {
            var d = each instanceof OnWeb w ? w.d() : each;
            if (d instanceof Colors c) colors = c;
            if (d instanceof Insets i) insets = i;
        }
        if (colors == null || insets == null) return;
        var b = new StringBuilder();
        for (var i = colors.paints.length - 1; i >= 0; i--) {
            var x = insets.boxes[Math.min(i, insets.boxes.length - 1)];
            if (!x.outside() || colors.paints[i].gradient()) continue;
            b.append(b.isEmpty() ? "" : ", ").append(x.same() ? "0 0 0 " + Num.px(-x.top()) : Num.px(-x.right()) + " " + Num.px(-x.bottom()) + " 0 0")
                .append(' ').append(colors.paints[i].web(p));
        }
        ring(b, p, colors.paints, insets.boxes);
        out.set("box-shadow", b.isEmpty() ? "none" : b.toString());
    }
}
