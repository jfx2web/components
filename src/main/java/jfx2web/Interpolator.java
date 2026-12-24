package jfx2web;

import java.util.function.DoubleUnaryOperator;
import javafx.util.Duration;

/** JavaFX's interpolators, with JavaFX's curves. */
public final class Interpolator {
    public static final Interpolator LINEAR = new Interpolator(t -> t);
    public static final Interpolator DISCRETE = new Interpolator(t -> t < 1 ? 0 : 1);
    public static final Interpolator EASE_BOTH = new Interpolator(t -> t < 0.2 ? 3.125 * t * t : t > 0.8 ? -3.125 * t * t + 6.25 * t - 2.125 : 1.25 * t - 0.125);
    public static final Interpolator EASE_IN = new Interpolator(t -> t < 0.2 ? 25.0 / 9 * t * t : 10.0 / 9 * t - 1.0 / 9);
    public static final Interpolator EASE_OUT = new Interpolator(t -> t > 0.8 ? -25.0 / 9 * t * t + 50.0 / 9 * t - 16.0 / 9 : 10.0 / 9 * t);

    private final DoubleUnaryOperator curve;
    /** A tangent interpolator's in and out: how long before and after its key frame (ms), and the value there; 0 ms: none. */
    double inTime, inValue, outTime, outValue;

    private Interpolator(DoubleUnaryOperator curve) { this.curve = curve; }

    /** A cubic Bezier from (0,0) to (1,1) with these two control points. */
    public static Interpolator SPLINE(double x1, double y1, double x2, double y2) {
        return new Interpolator(t -> {
            double low = 0, high = 1;
            for (var i = 0; i < 30; i++) {
                var mid = (low + high) / 2;
                if (bezier(mid, x1, x2) < t) low = mid;
                else high = mid;
            }
            return bezier(low, y1, y2);
        });
    }

    /** In a timeline: the slope before and after a key frame, as a point that far in time from it. Otherwise linear. */
    public static Interpolator TANGENT(Duration before, double valueBefore, Duration after, double valueAfter) {
        var i = new Interpolator(t -> t);
        i.inTime = before.toMillis();
        i.inValue = valueBefore;
        i.outTime = after.toMillis();
        i.outValue = valueAfter;
        return i;
    }

    public static Interpolator TANGENT(Duration time, double value) { return TANGENT(time, value, time, value); }

    private static double bezier(double s, double a, double b) {
        var r = 1 - s;
        return 3 * r * r * s * a + 3 * r * s * s * b + s * s * s;
    }

    double curve(double t) { return Math.max(0, Math.min(1, curve.applyAsDouble(Math.max(0, Math.min(1, t))))); }

    public double interpolate(double from, double to, double fraction) { return from + (to - from) * curve(fraction); }

    /** Numbers and colours are interpolated; anything else changes over at the end. */
    public Object interpolate(Object from, Object to, double fraction) {
        if (from instanceof Number a && to instanceof Number b) return number(interpolate(a.doubleValue(), b.doubleValue(), fraction), to);
        if (from instanceof Color a && to instanceof Color b) return a.interpolate(b, curve(fraction));
        return curve(fraction) < 1 ? from : to;
    }

    static Object number(double v, Object like) {
        if (like instanceof Integer) return (int) Math.round(v);
        if (like instanceof Long) return Math.round(v);
        return v;
    }
}
