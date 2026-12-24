package luvmlfx;

/** A colour, channels 0 to 1: the few members of JavaFX's Color that the colour picker needs. */
public final class Color {
    final double red, green, blue, opacity;

    private Color(double red, double green, double blue, double opacity) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.opacity = opacity;
    }

    public static Color rgb(int red, int green, int blue) { return rgb(red, green, blue, 1); }

    public static Color rgb(int red, int green, int blue, double opacity) { return new Color(red / 255.0, green / 255.0, blue / 255.0, opacity); }

    /** #rgb, #rrggbb or #rrggbbaa, with # or 0x or neither. */
    public static Color web(String text) {
        var h = text.startsWith("#") ? text.substring(1) : text.startsWith("0x") ? text.substring(2) : text;
        if (h.length() == 3) h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
        if (h.length() != 6 && h.length() != 8) throw new IllegalArgumentException("not a web colour: " + text);
        return rgb(channel(h, 0), channel(h, 2), channel(h, 4), h.length() == 8 ? channel(h, 6) / 255.0 : 1);
    }

    private static int channel(String h, int at) { return Integer.parseInt(h.substring(at, at + 2), 16); }

    /** Hue in degrees, saturation and brightness 0 to 1. */
    public static Color hsb(double hue, double saturation, double brightness) {
        return new Color(wave(5, hue, saturation, brightness), wave(3, hue, saturation, brightness), wave(1, hue, saturation, brightness), 1);
    }

    private static double wave(int n, double hue, double s, double v) {
        var k = (n + ((hue % 360 + 360) % 360) / 60) % 6;
        return v - v * s * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
    }

    public double getRed() { return red; }
    public double getGreen() { return green; }
    public double getBlue() { return blue; }
    public double getOpacity() { return opacity; }

    @Override public boolean equals(Object o) {
        return o instanceof Color c && c.red == red && c.green == green && c.blue == blue && c.opacity == opacity;
    }

    @Override public int hashCode() { return Double.hashCode(red * 31 * 31 + green * 31 + blue + opacity * 997); }
}
