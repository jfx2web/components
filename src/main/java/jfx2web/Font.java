package jfx2web;

/** A font: family, size in pixels, weight and posture. The default family is modena's, Segoe UI. */
public final class Font {
    static final String DEFAULT = "System";
    final String family;
    final double size;
    final FontWeight weight;
    final FontPosture posture;

    private Font(String family, double size, FontWeight weight, FontPosture posture) {
        this.family = family == null || family.isEmpty() ? DEFAULT : family;
        this.size = size < 0 ? 12 : size;
        this.weight = weight == null ? FontWeight.NORMAL : weight;
        this.posture = posture == null ? FontPosture.REGULAR : posture;
    }

    public Font(double size) { this(DEFAULT, size, null, null); }

    /** A full name as JavaFX takes it: "Arial Bold Italic" is the family Arial, bold and italic. */
    public Font(String name, double size) { this(family(name), size, weight(name), posture(name)); }

    private static String family(String name) {
        if (name == null) return null;
        var n = name;
        if (n.endsWith(" Italic")) n = n.substring(0, n.length() - 7);
        if (n.endsWith(" Bold")) n = n.substring(0, n.length() - 5);
        if (n.endsWith(" Regular")) n = n.substring(0, n.length() - 8);
        return n;
    }

    private static FontWeight weight(String name) { return name != null && (name.endsWith(" Bold") || name.endsWith(" Bold Italic")) ? FontWeight.BOLD : null; }
    private static FontPosture posture(String name) { return name != null && name.endsWith(" Italic") ? FontPosture.ITALIC : null; }

    public static Font font(double size) { return new Font(size); }
    public static Font font(String family) { return new Font(family, -1.0, null, null); }
    public static Font font(String family, double size) { return new Font(family, size, null, null); }
    public static Font font(String family, FontWeight weight, double size) { return new Font(family, size, weight, null); }
    public static Font font(String family, FontPosture posture, double size) { return new Font(family, size, null, posture); }
    public static Font font(String family, FontWeight weight, FontPosture posture, double size) { return new Font(family, size, weight, posture); }
    public static Font getDefault() { return new Font(12); }

    public double getSize() { return size; }
    public String getFamily() { return family; }
    public String getStyle() {
        var bold = weight.weight >= 600;
        return posture == FontPosture.ITALIC ? bold ? "Bold Italic" : "Italic" : bold ? "Bold" : "Regular";
    }
    public String getName() {
        var style = getStyle();
        return style.equals("Regular") ? family : family + " " + style;
    }

    /** The CSS family list: JavaFX's logical names, else the family with the default font behind it. */
    private String families() {
        var system = "\"Segoe UI\", system-ui, sans-serif";
        return switch (family.toLowerCase()) {
            case "system" -> system;
            case "monospaced" -> "\"Courier New\", monospace";
            case "serif" -> "\"Times New Roman\", serif";
            case "sansserif" -> "Arial, sans-serif";
            default -> "\"" + family + "\", " + system;
        };
    }

    /** As the CSS shorthand, which the canvas takes too. */
    public String css() { return (posture == FontPosture.ITALIC ? "italic " : "") + weight.weight + " " + size + "px " + families(); }

    /** This font with the -fx-font declarations of a JavaFX style; null if the style has none. */
    public Font styled(String style) { return FontStyle.of(style, this); }

    @Override public boolean equals(Object o) { return o instanceof Font f && f.css().equals(css()); }
    @Override public int hashCode() { return css().hashCode(); }
}
