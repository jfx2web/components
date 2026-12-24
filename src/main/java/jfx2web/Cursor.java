package jfx2web;

/** JavaFX's cursors as the CSS cursors of the same meaning. */
public final class Cursor {
    public static final Cursor DEFAULT = of("DEFAULT", "default"), CROSSHAIR = of("CROSSHAIR", "crosshair"), TEXT = of("TEXT", "text"), WAIT = of("WAIT", "wait"), HAND = of("HAND", "pointer"),
        OPEN_HAND = of("OPEN_HAND", "grab"), CLOSED_HAND = of("CLOSED_HAND", "grabbing"), MOVE = of("MOVE", "move"), DISAPPEAR = of("DISAPPEAR", "no-drop"), NONE = of("NONE", "none"),
        H_RESIZE = of("H_RESIZE", "ew-resize"), V_RESIZE = of("V_RESIZE", "ns-resize"), N_RESIZE = of("N_RESIZE", "n-resize"), S_RESIZE = of("S_RESIZE", "s-resize"), E_RESIZE = of("E_RESIZE", "e-resize"),
        W_RESIZE = of("W_RESIZE", "w-resize"), NE_RESIZE = of("NE_RESIZE", "ne-resize"), NW_RESIZE = of("NW_RESIZE", "nw-resize"), SE_RESIZE = of("SE_RESIZE", "se-resize"), SW_RESIZE = of("SW_RESIZE", "sw-resize");

    final String css;

    private final String name;

    private Cursor(String name, String css) {
        this.name = name;
        this.css = css;
    }

    private static Cursor of(String name, String css) { return new Cursor(name, css); }

    /** A cursor from a picture. */
    public static Cursor cursor(String url) { return of(url, "url(\"" + url + "\"), auto"); }

    @Override public String toString() { return name; }
}
