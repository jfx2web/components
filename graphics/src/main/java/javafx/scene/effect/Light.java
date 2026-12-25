package javafx.scene.effect;

import javafx.scene.paint.Color;
import jfx2web.SvgFilter;

import javafx.beans.Observable;
import javafx.beans.property.*;

/** The light of a {@link Lighting}: from far away, from a point, or a spot. */
public abstract class Light {
    final ObjectProperty<Color> color = new SimpleObjectProperty<>(this, "color", Color.WHITE);

    Light() { }

    public final ObjectProperty<Color> colorProperty() { return color; }
    public final Color getColor() { return color.get(); }
    public final void setColor(Color v) { color.set(v); }

    /** What its look depends on. */
    abstract Observable[] web_parts();

    /** The svg element of this light inside a lighting primitive. */
    abstract void web_into(org.teavm.jso.JSObject primitive);

    public static class Distant extends Light {
        final DoubleProperty azimuth = new SimpleDoubleProperty(this, "azimuth", 45), elevation = new SimpleDoubleProperty(this, "elevation", 45);

        public Distant() { }

        public Distant(double azimuth, double elevation, Color color) {
            setAzimuth(azimuth);
            setElevation(elevation);
            setColor(color);
        }

        @Override Observable[] web_parts() { return new Observable[] { color, azimuth, elevation }; }

        @Override void web_into(org.teavm.jso.JSObject p) { SvgFilter.primitive(p, "feDistantLight", "azimuth", "" + getAzimuth(), "elevation", "" + getElevation()); }

        public final DoubleProperty azimuthProperty() { return azimuth; }
        public final double getAzimuth() { return azimuth.get(); }
        public final void setAzimuth(double v) { azimuth.set(v); }
        public final DoubleProperty elevationProperty() { return elevation; }
        public final double getElevation() { return elevation.get(); }
        public final void setElevation(double v) { elevation.set(v); }
    }

    public static class Point extends Light {
        final DoubleProperty x = new SimpleDoubleProperty(this, "x"), y = new SimpleDoubleProperty(this, "y"), z = new SimpleDoubleProperty(this, "z");

        public Point() { }

        public Point(double x, double y, double z, Color color) {
            setX(x);
            setY(y);
            setZ(z);
            setColor(color);
        }

        @Override Observable[] web_parts() { return new Observable[] { color, x, y, z }; }

        @Override void web_into(org.teavm.jso.JSObject p) { SvgFilter.primitive(p, "fePointLight", "x", "" + getX(), "y", "" + getY(), "z", "" + getZ()); }

        public final DoubleProperty xProperty() { return x; }
        public final double getX() { return x.get(); }
        public final void setX(double v) { x.set(v); }
        public final DoubleProperty yProperty() { return y; }
        public final double getY() { return y.get(); }
        public final void setY(double v) { y.set(v); }
        public final DoubleProperty zProperty() { return z; }
        public final double getZ() { return z.get(); }
        public final void setZ(double v) { z.set(v); }
    }

    public static class Spot extends Point {
        final DoubleProperty pointsAtX = new SimpleDoubleProperty(this, "pointsAtX"), pointsAtY = new SimpleDoubleProperty(this, "pointsAtY");
        final DoubleProperty pointsAtZ = new SimpleDoubleProperty(this, "pointsAtZ"), specularExponent = new SimpleDoubleProperty(this, "specularExponent", 1);

        public Spot() { }

        public Spot(double x, double y, double z, double specularExponent, Color color) {
            super(x, y, z, color);
            setSpecularExponent(specularExponent);
        }

        @Override Observable[] web_parts() { return new Observable[] { color, x, y, z, pointsAtX, pointsAtY, pointsAtZ, specularExponent }; }

        @Override
        void web_into(org.teavm.jso.JSObject p) {
            SvgFilter.primitive(p, "feSpotLight", "x", "" + getX(), "y", "" + getY(), "z", "" + getZ(), "pointsAtX", "" + getPointsAtX(),
                "pointsAtY", "" + getPointsAtY(), "pointsAtZ", "" + getPointsAtZ(), "specularExponent", "" + getSpecularExponent());
        }

        public final double getPointsAtX() { return pointsAtX.get(); }
        public final void setPointsAtX(double v) { pointsAtX.set(v); }
        public final double getPointsAtY() { return pointsAtY.get(); }
        public final void setPointsAtY(double v) { pointsAtY.set(v); }
        public final double getPointsAtZ() { return pointsAtZ.get(); }
        public final void setPointsAtZ(double v) { pointsAtZ.set(v); }
        public final double getSpecularExponent() { return specularExponent.get(); }
        public final void setSpecularExponent(double v) { specularExponent.set(v); }
    }
}
