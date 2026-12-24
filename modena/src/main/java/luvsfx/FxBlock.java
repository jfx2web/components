package luvsfx;

import static luvsfx.FxValues.*;

import java.util.Map;

/** What declarations of one block mean only together: read before each is translated by itself. */
final class FxBlock {
    private FxBlock() {}

    static void settle(Map<String, String> block) {
        images(block);
        borderImage(block);
    }

    /** An image keeps its size unless one is given, and a plain colour lies under it. */
    private static void images(Map<String, String> block) {
        var image = block.get("-fx-background-image");
        if (image == null || image.equalsIgnoreCase("null")) return;
        block.putIfAbsent("-fx-background-size", "auto");
        var colours = block.get("-fx-background-color");
        if (colours == null || split(colours, ',').size() > 1 || colours.contains("gradient") || colours.equalsIgnoreCase("null")) return;
        block.remove("-fx-background-color");
        block.put("background-color", paint(colours).web(Palette.MODENA));
    }

    /** JavaFX takes a negative padding back from the room of a border image; CSS has no negative padding, so its border gets narrower. */
    private static void borderImage(Map<String, String> block) {
        String width = block.get("-fx-border-image-width"), padding = block.get("-fx-padding");
        if (width == null || padding == null || !padding.contains("-")) return;
        Box image = box(width), inner = box(padding);
        block.put("-fx-padding", px(Math.max(0, inner.top()), Math.max(0, inner.right()), Math.max(0, inner.bottom()), Math.max(0, inner.left())));
        block.put("border-width", px(image.top() + Math.min(0, inner.top()), image.right() + Math.min(0, inner.right()),
            image.bottom() + Math.min(0, inner.bottom()), image.left() + Math.min(0, inner.left())));
    }

    private static String px(double top, double right, double bottom, double left) {
        return Num.px(top) + " " + Num.px(right) + " " + Num.px(bottom) + " " + Num.px(left);
    }
}
