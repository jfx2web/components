package jfx2web;

import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The part the two gradients share: the stops, and their definition in an svg element. */
public final class Gradients {
    private Gradients() {}

    private static int ids;

    public static List<Stop> stops(Stop[] stops) {
        var sorted = stops.clone();
        Arrays.sort(sorted, Comparator.comparingDouble(Stop::offset));
        return List.of(sorted);
    }

    public static boolean opaque(List<Stop> stops) { return stops.stream().allMatch(s -> s.color().isOpaque()); }

    public static JSObject define(JSObject svg, String tag, boolean proportional, CycleMethod cycle, List<Stop> stops) {
        var gradient = Gfx.svg(svg, tag);
        Gfx.set(gradient, "id", "luvfx-paint" + ++ids);
        Gfx.set(gradient, "gradientUnits", proportional ? "objectBoundingBox" : "userSpaceOnUse");
        Gfx.set(gradient, "spreadMethod", cycle.web_svg);
        for (var s : stops) {
            var stop = Gfx.svg(gradient, "stop");
            Gfx.set(stop, "offset", s.offset());
            Gfx.set(stop, "stop-color", s.color().web_css());
        }
        return gradient;
    }

    public static String url(JSObject gradient) { return "url(#" + Gfx.get(gradient, "id") + ")"; }

    public static Object canvas(JSObject gradient, List<Stop> stops) {
        for (var s : stops) colorStop(gradient, s.offset(), s.color().web_css());
        return gradient;
    }

    @JSBody(params = {"c", "a", "b", "x", "y"}, script = "return c.createLinearGradient(a, b, x, y);")
    public static native JSObject linear(JSObject c, double a, double b, double x, double y);

    @JSBody(params = {"c", "a", "b", "x", "y", "r"}, script = "return c.createRadialGradient(a, b, 0, x, y, r);")
    public static native JSObject radial(JSObject c, double a, double b, double x, double y, double r);

    @JSBody(params = {"g", "at", "color"}, script = "g.addColorStop(at, color);")
    static native void colorStop(JSObject g, double at, String color);
}
