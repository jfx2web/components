package jfx2web;

/** A font: family, size in pixels, weight and posture. The default family is modena's, Segoe UI. */
public final class Font {
    static final String DEFAULT = "System";
    final String family;
    final double size;
    final FontWeight weight;
    final FontPosture posture;

    private Font(String family, double size, FontWeight weight, FontPosture posture) {
        this.family = family == null ? DEFAULT : family;
        this.size = size;
        this.weight = weight == null ? FontWeight.NORMAL : weight;
        this.posture = posture == null ? FontPosture.REGULAR : posture;
    }

    public Font(double size) { this(DEFAULT, size, null, null); }
    public Font(String name, double size) { this(name, size, null, null); }

    public static Font font(double size) { return new Font(size); }
    public static Font font(String family) { return new Font(family, 12); }
    public static Font font(String family, double size) { return new Font(family, size); }
    public static Font font(String family, FontWeight weight, double size) { return new Font(family, size, weight, null); }
    public static Font font(String family, FontWeight weight, FontPosture posture, double size) { return new Font(family, size, weight, posture); }
    public static Font getDefault() { return new Font(12); }

    public double getSize() { return size; }
    public String getFamily() { return family; }

    /** As the CSS shorthand, which the canvas takes too. */
    String css() {
        var name = family.equals(DEFAULT) ? "\"Segoe UI\", system-ui, sans-serif" : "\"" + family + "\"";
        return (posture == FontPosture.ITALIC ? "italic " : "") + weight.weight + " " + size + "px " + name;
    }
}
