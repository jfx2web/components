package luvsfx;

/** A colour, channels 0 to 1, with JavaFX's own colour arithmetic: {@link #derive} and {@link #ladder} give what JavaFX gives. */
public record Rgba(double r, double g, double b, double a) implements Paint {

    /** #rgb, #rrggbb or #rrggbbaa. */
    public static Rgba hex(String s) {
        var h = s.startsWith("#") ? s.substring(1) : s;
        if (h.length() == 3) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
        if (h.length() != 6 && h.length() != 8) throw new IllegalArgumentException("a colour is #rgb, #rrggbb or #rrggbbaa: " + s);
        return new Rgba(channel(h, 0), channel(h, 2), channel(h, 4), h.length() == 8 ? channel(h, 6) : 1);
    }

    private static double channel(String h, int at) { return Integer.parseInt(h.substring(at, at + 2), 16) / 255.0; }

    /** JavaFX's brightness: 0 black, 1 white. */
    public double brightness() { return 0.3 * r + 0.59 * g + 0.11 * b; }

    /** How far derive really moves this colour: JavaFX moves light and dark colours by different shares of what is asked. */
    double step(double by) {
        var y = brightness();
        var k = by > 0 ? by * (y > 0.85 ? 1.6 : y > 0.6 ? 1 : y > 0.5 ? 0.9 : y > 0.4 ? 0.8 : y > 0.3 ? 0.7 : 0.6)
            : y < 0.2 ? by * 0.6 : by;
        return Math.max(-1, Math.min(1, k));
    }

    /** JavaFX's derive(colour, by): lighter for a positive share (0.2 is 20%), darker for a negative one. */
    public Rgba derive(double by) {
        var k = step(by);
        var max = Math.max(r, Math.max(g, b));
        var min = Math.min(r, Math.min(g, b));
        var saturation = max == 0 ? 0 : (max - min) / max;
        return k > 0 ? hsb((int) hue(max, min), saturation * (1 - k), max + (1 - max) * k, a) : hsb((int) hue(max, min), saturation, max * (1 + k), a);
    }

    private double hue(double max, double min) {
        if (max == min) return 0;
        double red = (max - r) / (max - min), green = (max - g) / (max - min), blue = (max - b) / (max - min);
        var h = (r == max ? blue - green : g == max ? 2 + red - blue : 4 + green - red) / 6;
        return (h < 0 ? h + 1 : h) * 360;
    }

    /** The hue in degrees, 0 to 360. */
    public double hue() { return hue(Math.max(r, Math.max(g, b)), Math.min(r, Math.min(g, b))); }

    /** A colour from hue (0 to 360), saturation, brightness and opacity, by JavaFX's arithmetic. */
    public static Rgba hsb(double hue, double s, double v, double a) {
        return new Rgba(wave(5, hue, s, v), wave(3, hue, s, v), wave(1, hue, s, v), a);
    }

    private static double wave(int n, double hue, double s, double v) {
        var k = (n + hue / 60) % 6;
        return v - v * s * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
    }

    /** JavaFX's ladder: the colour that belongs to this one's brightness, mixed between the two nearest steps. */
    public Rgba ladder(Step... steps) {
        var y = brightness();
        var below = steps[0];
        for (var step : steps) {
            if (step.at() >= y) return step == below || step.at() == below.at() ? step.color() : below.color().mix(step.color(), (y - below.at()) / (step.at() - below.at()));
            below = step;
        }
        return below.color();
    }

    /** Mixed in linear light, as JavaFX's ladder does since 25 (its gradients and transitions mix the plain channels). */
    Rgba mix(Rgba to, double t) { return new Rgba(mix(r, to.r, t), mix(g, to.g, t), mix(b, to.b, t), a + (to.a - a) * t); }

    private static double mix(double from, double to, double t) { return from == to ? from : encoded(linear(from) + (linear(to) - linear(from)) * t); }
    private static double linear(double v) { return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); }
    private static double encoded(double v) { return v <= 0.0031308 ? v * 12.92 : 1.055 * Math.pow(v, 1 / 2.4) - 0.055; }

    @Override public String fx() { return css(); }
    @Override public String web(Palette p) { return css(); }

    /** #rrggbb, or #rrggbbaa when it is not opaque. */
    public String css() { return "#" + pair(r) + pair(g) + pair(b) + (a >= 1 ? "" : pair(a)); }

    private static String pair(double v) {
        var n = (int) Math.round(v * 255);
        return (n < 16 ? "0" : "") + Integer.toHexString(n);
    }
}
