package javafx.animation;

import javafx.scene.Node;
import javafx.scene.shape.Shape;
import jfx2web.Graphic;
import jfx2web.Outline;

import java.util.ArrayList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;

/** Moves a node's centre along a shape's edge (in the parent's coordinates), by its translate, and turns it to the direction if asked. */
public final class PathTransition extends Transition {
    public enum OrientationType { NONE, ORTHOGONAL_TO_TANGENT }

    final ObjectProperty<Shape> path = new SimpleObjectProperty<>(this, "path");
    final ObjectProperty<OrientationType> orientation = new SimpleObjectProperty<>(this, "orientation", OrientationType.NONE);
    /** The path as pieces: from x, y; to x, y; and the length up to the piece's end. */
    private final ArrayList<double[]> pieces = new ArrayList<>();
    private double centreX, centreY;

    public PathTransition() { }

    public PathTransition(Duration duration, Shape path) {
        setDuration(duration);
        setPath(path);
    }

    public PathTransition(Duration duration, Shape path, Node node) {
        this(duration, path);
        setNode(node);
    }

    @Override
    protected void web_prepare(Node inherited) {
        super.web_prepare(inherited);
        pieces.clear();
        if (path.get() == null) return;
        var outline = Outline.placed(path.get());
        var length = 0.0;
        for (var i = 0; i < outline.loops.size(); i++) {
            var loop = outline.loops.get(i);
            var steps = outline.closed.get(i) ? loop.size() : loop.size() - 1;
            for (var k = 0; k < steps; k++) {
                double[] a = loop.get(k), b = loop.get((k + 1) % loop.size());
                var piece = Math.hypot(b[0] - a[0], b[1] - a[1]);
                if (piece == 0) continue;
                length += piece;
                pieces.add(new double[] { a[0], a[1], b[0], b[1], length });
            }
        }
        if (web_target instanceof Graphic g) {
            var box = g.getLayoutBounds();
            centreX = box.getMinX() + box.getWidth() / 2;
            centreY = box.getMinY() + box.getHeight() / 2;
        } else {
            var box = web_target.getBoundsInParent();
            centreX = box.getWidth() / 2;
            centreY = box.getHeight() / 2;
        }
    }

    @Override
    protected void interpolate(double f) {
        if (pieces.isEmpty() || web_target == null) return;
        var at = f * pieces.get(pieces.size() - 1)[4];
        int low = 0, high = pieces.size() - 1;
        while (low < high) {
            var mid = (low + high) / 2;
            if (pieces.get(mid)[4] < at) low = mid + 1;
            else high = mid;
        }
        var p = pieces.get(low);
        double dx = p[2] - p[0], dy = p[3] - p[1], length = Math.hypot(dx, dy), t = 1 - (p[4] - at) / length;
        web_target.setTranslateX(p[0] + dx * t - centreX - web_target.getLayoutX());
        web_target.setTranslateY(p[1] + dy * t - centreY - web_target.getLayoutY());
        if (getOrientation() == OrientationType.ORTHOGONAL_TO_TANGENT) web_target.setRotate(Math.toDegrees(Math.atan2(dy, dx)));
    }

    public ObjectProperty<Shape> pathProperty() { return path; }
    public Shape getPath() { return path.get(); }
    public void setPath(Shape v) { path.set(v); }
    public ObjectProperty<OrientationType> orientationProperty() { return orientation; }
    public OrientationType getOrientation() { return orientation.get(); }
    public void setOrientation(OrientationType v) { orientation.set(v); }
}
