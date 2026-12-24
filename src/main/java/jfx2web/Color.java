package jfx2web;

import luvsfx.Rgba;
import org.teavm.jso.JSObject;

/** JavaFX's colour: channels and opacity from 0 to 1, immutable. */
public final class Color extends Paint implements NamedColors {
    final double red, green, blue, opacity;

    public Color(double red, double green, double blue, double opacity) {
        this.red = in(red);
        this.green = in(green);
        this.blue = in(blue);
        this.opacity = in(opacity);
    }

    private static double in(double v) {
        if (!(v >= 0 && v <= 1)) throw new IllegalArgumentException("a colour channel is 0 to 1: " + v);
        return v;
    }

    static Color hex(int rgb) { return rgb(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255); }
    static Color of(Rgba c) { return new Color(c.r(), c.g(), c.b(), c.a()); }

    public static Color color(double red, double green, double blue) { return new Color(red, green, blue, 1); }
    public static Color color(double red, double green, double blue, double opacity) { return new Color(red, green, blue, opacity); }
    public static Color rgb(int red, int green, int blue) { return rgb(red, green, blue, 1); }
    public static Color rgb(int red, int green, int blue, double opacity) { return new Color(red / 255.0, green / 255.0, blue / 255.0, opacity); }
    public static Color gray(double gray) { return gray(gray, 1); }
    public static Color gray(double gray, double opacity) { return new Color(gray, gray, gray, opacity); }
    public static Color grayRgb(int gray) { return rgb(gray, gray, gray); }
    public static Color grayRgb(int gray, double opacity) { return rgb(gray, gray, gray, opacity); }
    public static Color hsb(double hue, double saturation, double brightness) { return hsb(hue, saturation, brightness, 1); }

    public static Color hsb(double hue, double saturation, double brightness, double opacity) {
        return of(Rgba.hsb((hue % 360 + 360) % 360, in(saturation), in(brightness), in(opacity)));
    }

    public static Color web(String color) { return ColorParser.parse(color); }

    public static Color web(String color, double opacity) {
        var c = web(color);
        return new Color(c.red, c.green, c.blue, c.opacity * opacity);
    }

    public static Color valueOf(String value) { return web(value); }

    public double getRed() { return red; }
    public double getGreen() { return green; }
    public double getBlue() { return blue; }
    public double getOpacity() { return opacity; }
    @Override public boolean isOpaque() { return opacity >= 1; }

    public double getHue() { return rgba().hue(); }
    public double getBrightness() { return Math.max(red, Math.max(green, blue)); }

    public double getSaturation() {
        var max = getBrightness();
        return max == 0 ? 0 : (max - Math.min(red, Math.min(green, blue))) / max;
    }

    public Color deriveColor(double hueShift, double saturationFactor, double brightnessFactor, double opacityFactor) {
        var bright = getBrightness();
        if (bright == 0 && brightnessFactor > 1) bright = 0.05;
        return hsb(getHue() + hueShift, clamp(getSaturation() * saturationFactor), clamp(bright * brightnessFactor), clamp(opacity * opacityFactor));
    }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }

    public Color brighter() { return deriveColor(0, 1, 1 / 0.7, 1); }
    public Color darker() { return deriveColor(0, 1, 0.7, 1); }
    public Color saturate() { return deriveColor(0, 1 / 0.7, 1, 1); }
    public Color desaturate() { return deriveColor(0, 0.7, 1, 1); }
    public Color invert() { return new Color(1 - red, 1 - green, 1 - blue, opacity); }
    public Color grayscale() { return gray(0.21 * red + 0.71 * green + 0.07 * blue, opacity); }

    public Color interpolate(Color end, double t) {
        if (t <= 0) return this;
        if (t >= 1) return end;
        return new Color(red + (end.red - red) * t, green + (end.green - green) * t, blue + (end.blue - blue) * t, opacity + (end.opacity - opacity) * t);
    }

    private Rgba rgba() { return new Rgba(red, green, blue, opacity); }

    /** The colour as CSS text. */
    public String css() { return rgba().css(); }

    @Override public String svg(JSObject svg) { return css(); }
    @Override public Object canvas(JSObject context, double x, double y, double width, double height) { return css(); }

    @Override public boolean equals(Object o) { return o instanceof Color c && c.red == red && c.green == green && c.blue == blue && c.opacity == opacity; }
    @Override public int hashCode() { return Double.hashCode(red * 7 + green * 31 + blue * 131 + opacity * 1021); }

    /** JavaFX's form: 0xrrggbbaa. */
    @Override public String toString() {
        var s = new Color(red, green, blue, 1).css().substring(1);
        var a = Integer.toHexString((int) Math.round(opacity * 255));
        return "0x" + s + (a.length() < 2 ? "0" + a : a);
    }
}
