package jfx2web;

/** JavaFX's cursors as the CSS cursors of the same meaning. */
public final class Cursor {
    public static final Cursor DEFAULT = of("default"), CROSSHAIR = of("crosshair"), TEXT = of("text"), WAIT = of("wait"), HAND = of("pointer"),
        OPEN_HAND = of("grab"), CLOSED_HAND = of("grabbing"), MOVE = of("move"), DISAPPEAR = of("no-drop"), NONE = of("none"),
        H_RESIZE = of("ew-resize"), V_RESIZE = of("ns-resize"), N_RESIZE = of("n-resize"), S_RESIZE = of("s-resize"), E_RESIZE = of("e-resize"),
        W_RESIZE = of("w-resize"), NE_RESIZE = of("ne-resize"), NW_RESIZE = of("nw-resize"), SE_RESIZE = of("se-resize"), SW_RESIZE = of("sw-resize");

    final String css;

    private Cursor(String css) { this.css = css; }

    private static Cursor of(String css) { return new Cursor(css); }

    /** A cursor from a picture. */
    public static Cursor cursor(String url) { return of("url(\"" + url + "\"), auto"); }

    @Override public String toString() { return css; }
}
