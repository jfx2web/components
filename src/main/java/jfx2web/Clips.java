package jfx2web;

import javafx.beans.InvalidationListener;

/** A clip node as a CSS clip-path of the clipped element. */
final class Clips {
    private Clips() {}

    static String css(Node clip) {
        if (clip instanceof Rectangle r) {
            var round = r.getArcWidth() > 0 || r.getArcHeight() > 0 ? " round " + r.getArcWidth() / 2 + "px / " + r.getArcHeight() / 2 + "px" : "";
            var x = r.getX() + r.getLayoutX() + r.getTranslateX();
            var y = r.getY() + r.getLayoutY() + r.getTranslateY();
            return "xywh(" + x + "px " + y + "px " + r.getWidth() + "px " + r.getHeight() + "px" + round + ")";
        }
        if (clip instanceof Circle c)
            return "circle(" + c.getRadius() + "px at " + (c.getCenterX() + c.getLayoutX() + c.getTranslateX()) + "px " + (c.getCenterY() + c.getLayoutY() + c.getTranslateY()) + "px)";
        throw new UnsupportedOperationException("a clip is a Rectangle or a Circle here");
    }

    static void watch(Node clip, InvalidationListener listener, boolean on) {
        if (clip instanceof Rectangle r)
            for (var p : new javafx.beans.Observable[] {r.xProperty(), r.yProperty(), r.widthProperty(), r.heightProperty(), r.arcWidthProperty(), r.arcHeightProperty(),
                r.layoutXProperty(), r.layoutYProperty(), r.translateXProperty(), r.translateYProperty()})
                if (on) p.addListener(listener); else p.removeListener(listener);
        if (clip instanceof Circle c)
            for (var p : new javafx.beans.Observable[] {c.centerXProperty(), c.centerYProperty(), c.radiusProperty(), c.layoutXProperty(), c.layoutYProperty(), c.translateXProperty(), c.translateYProperty()})
                if (on) p.addListener(listener); else p.removeListener(listener);
    }
}
