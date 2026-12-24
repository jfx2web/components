package jfx2web;

import javafx.beans.InvalidationListener;

/** A clip shape as a CSS clip-path of the clipped element: only its outline counts, not its paint. */
final class Clips {
    private Clips() {}

    static String css(Node clip) { return css(clip, 0, 0); }

    /** {@code originX, originY}: where the clipped node's own coordinates begin, from its element's corner. */
    static String css(Node clip, double originX, double originY) {
        if (!(clip instanceof Shape shape)) throw new UnsupportedOperationException("a clip is a shape here");
        return "path('" + Outline.placed(shape).moved(Matrix.translate(-originX, -originY)).data(true) + "')";
    }

    static void watch(Node clip, InvalidationListener listener, boolean on) {
        if (!(clip instanceof Shape shape)) return;
        shape.watch(listener, on);
        for (var p : new javafx.beans.Observable[] { shape.layoutXProperty(), shape.layoutYProperty(), shape.translateXProperty(), shape.translateYProperty(),
            shape.scaleXProperty(), shape.scaleYProperty(), shape.rotateProperty() })
            if (on) p.addListener(listener);
            else p.removeListener(listener);
    }
}
