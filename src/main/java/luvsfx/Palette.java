package luvsfx;

import static luvsfx.Look.*;

/**
 * The colours in force: the theme's base and accent, and the -fx-color and -fx-background of the moment. Everything else
 * in modena is worked out from these, by the same rules as in modena.css, so a dark base gives JavaFX's dark modena.
 */
public record Palette(Rgba base, Rgba accent, Rgba focus, Rgba color, Rgba background) {
    static final Rgba BLACK = Rgba.hex("#000"), WHITE = Rgba.hex("#fff");

    public static final Palette MODENA = of("#ececec", "#0096c9", "#039ed3");

    public static Palette of(String base, String accent, String focus) { return of(Rgba.hex(base), Rgba.hex(accent), Rgba.hex(focus)); }
    static Palette of(Rgba base, Rgba accent, Rgba focus) { return new Palette(base, accent, focus, base, base.derive(0.264)); }

    Palette withBase(Rgba c) { return of(c, accent, focus); }
    Palette withColor(Rgba c) { return new Palette(base, accent, focus, c, background); }
    Palette withBackground(Rgba c) { return new Palette(base, accent, focus, color, c); }

    /** modena's TOP-COLOR of a tool bar, lightened: the base, lighter by up to 46 % the lighter it is. */
    public Rgba top(double by) { return base.ladder(new Step(base, 0), new Step(base.derive(0.46), 1)).derive(by); }

    /** The colour itself; for a looked-up gradient, its first colour. */
    public Rgba color(Paint paint) {
        return switch (paint) {
            case Rgba c -> c;
            case Look look -> look(look);
            case Derived d -> color(d.from()).derive(d.by());
            default -> throw new IllegalArgumentException("not a single colour: " + paint.fx());
        };
    }

    private Rgba look(Look look) {
        return switch (look) {
            case BASE -> base;
            case ACCENT, SELECTION_BAR -> accent;
            case FOCUS_COLOR -> focus;
            case FAINT_FOCUS_COLOR -> new Rgba(focus.r(), focus.g(), focus.b(), 0x22 / 255.0);
            case DEFAULT_BUTTON -> Rgba.hex("#abd8ed");
            case CONTROL_INNER_BACKGROUND -> base.derive(0.8);
            case CONTROL_INNER_BACKGROUND_ALT -> base.derive(0.8).derive(-0.02);
            case TEXT_INNER_COLOR -> textOn(base.derive(0.8));
            case HOVER_BASE -> base.ladder(new Step(base.derive(0.2), 0.2), new Step(base.derive(0.3), 0.35), new Step(base.derive(0.4), 0.5));
            case PRESSED_BASE -> base.derive(-0.06);
            case SELECTION_BAR_NON_FOCUSED -> Rgba.hex("#d3d3d3");
            case SELECTION_BAR_TEXT -> textOn(accent);
            case DARK_TEXT_COLOR -> BLACK;
            case MID_TEXT_COLOR -> Rgba.hex("#333");
            case LIGHT_TEXT_COLOR -> WHITE;
            case BACKGROUND -> background;
            case TEXT_BACKGROUND_COLOR -> textOn(background);
            case TEXT_BOX_BORDER -> background.ladder(new Step(BLACK, 0.1), new Step(background.derive(-0.15), 0.3));
            case SHADOW_HIGHLIGHT_COLOR -> background.ladder(new Step(white(0.07), 0), new Step(white(0.07), 0.7), new Step(white(0.7), 0.9), new Step(white(0.75), 1));
            case COLOR -> color;
            case BOX_BORDER -> color.ladder(new Step(BLACK, 0.2), new Step(color.derive(-0.15), 0.3));
            case OUTER_BORDER -> color.derive(-0.23);
            case TEXT_BASE_COLOR -> textOn(color);
            case MARK_COLOR -> color.ladder(new Step(WHITE, 0.3), new Step(color.derive(-0.63), 0.31));
            case MARK_HIGHLIGHT_COLOR -> color.ladder(new Step(color.derive(0.8), 0.6), new Step(WHITE, 0.7));
            case INNER_BORDER -> color.ladder(shade(0.3, 0), shade(0.2, 0.4), shade(0.25, 0.6), shade(0.55, 0.8), shade(0.55, 0.9), shade(0.75, 1));
            case INNER_BORDER_HORIZONTAL, INNER_BORDER_BOTTOMUP -> color.derive(0.55);
            case BODY_COLOR -> color.ladder(shade(0.08, 0.75), shade(0.1, 0.8));
            case BODY_COLOR_BOTTOMUP, BODY_COLOR_TO_RIGHT -> color.derive(0.1);
        };
    }

    /** The value of a looked-up colour as CSS text: a colour, or the whole gradient. */
    String value(Look look) {
        var from = look(look).css();
        return switch (look) {
            case INNER_BORDER -> gradient("bottom", from, color.ladder(shade(0.2, 0), shade(0.1, 0.2), shade(0.05, 0.4), shade(-0.02, 0.6), shade(-0.05, 1)));
            case INNER_BORDER_HORIZONTAL -> gradient("right", from, color.derive(-0.05));
            case INNER_BORDER_BOTTOMUP -> gradient("top", from, color.derive(-0.05));
            case BODY_COLOR -> gradient("bottom", from, color.derive(-0.08));
            case BODY_COLOR_BOTTOMUP -> gradient("top", from, color.derive(-0.06));
            case BODY_COLOR_TO_RIGHT -> gradient("right", from, color.derive(-0.06));
            default -> from;
        };
    }

    private static String gradient(String to, String from, Rgba end) { return "linear-gradient(to " + to + ", " + from + ", " + end.css() + ")"; }
    private static Rgba white(double alpha) { return new Rgba(1, 1, 1, alpha); }
    private Step shade(double by, double at) { return new Step(color.derive(by), at); }

    /** Black, dark grey or white text, whichever reads best on this colour. */
    private static Rgba textOn(Rgba c) {
        return c.ladder(new Step(WHITE, 0.45), new Step(BLACK, 0.46), new Step(BLACK, 0.59), new Step(Rgba.hex("#333"), 0.6));
    }
}
