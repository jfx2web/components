package jfx2web;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/** One of a node's {@code getTransforms()}: live, in the node's own coordinates, drawn as CSS transforms. */
public abstract class Transform {
    private final List<Runnable> followers = new ArrayList<>(1);

    Transform() { }

    final DoubleProperty number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> changed());
        return p;
    }

    final void changed() { for (var follower : followers) follower.run(); }
    final void follow(Runnable follower) { followers.add(follower); }
    final void unfollow(Runnable follower) { followers.remove(follower); }

    /** What it does in the plane (a turn out of the plane as seen from the front). */
    abstract Matrix matrix();

    String css() { return matrix().css(); }

    public static Translate translate(double x, double y) { return new Translate(x, y); }
    public static Rotate rotate(double angle, double pivotX, double pivotY) { return new Rotate(angle, pivotX, pivotY); }
    public static Scale scale(double x, double y) { return new Scale(x, y); }
    public static Scale scale(double x, double y, double pivotX, double pivotY) { return new Scale(x, y, pivotX, pivotY); }
    public static Shear shear(double x, double y) { return new Shear(x, y); }
    public static Affine affine(double mxx, double myx, double mxy, double myy, double tx, double ty) { return new Affine(mxx, mxy, tx, myx, myy, ty); }
}
