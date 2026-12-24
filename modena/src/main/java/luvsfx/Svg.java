package luvsfx;

/** An SVG path as a CSS image, stretched from the path's bounds to whatever it is put on. */
final class Svg {
    private Svg() {}

    static String url(String path, double x, double y, double width, double height, String fill) {
        return "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='" + Num.of(x) + " " + Num.of(y) + " " + Num.of(width) + " " + Num.of(height)
            + "' preserveAspectRatio='none'%3E%3Cpath " + (fill == null ? "" : "fill='" + fill.replace("#", "%23") + "' ") + "d='" + path + "'/%3E%3C/svg%3E\")";
    }

    /** -fx-shape; on the web a mask. */
    record Shape(String path, double x, double y, double width, double height) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-shape", "\"" + path + "\""); }

        @Override public void web(Out out, Palette p) {
            out.set("mask-image", url(path, x, y, width, height, null));
            out.set("mask-size", "100% 100%");
            out.set("mask-position", "center");
            out.set("mask-repeat", "no-repeat");
        }
    }

    /** Web only: a shape in one colour as a background layer on top of the others, for elements a mask would cut. */
    record Image(String path, double x, double y, double width, double height, Paint fill, String at, String size) implements Decl {
        @Override public void fx(Out out) {}

        @Override public void web(Out out, Palette p) {
            out.over("background-image", url(path, x, y, width, height, p.color(fill).css()));
            out.over("background-position", at);
            out.over("background-size", size);
            out.set("background-repeat", "no-repeat");
        }
    }
}
