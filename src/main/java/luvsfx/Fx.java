package luvsfx;

import luvsfx.Layers.*;

/** The JavaFX CSS vocabulary: background_color(OUTER_BORDER, BODY_COLOR) is -fx-background-color, and its web counterpart. */
public final class Fx {
    private Fx() {}

    public static Paint derive(Paint from, double by) { return from instanceof Rgba c ? c.derive(by) : new Derived(from, by); }
    public static Rgba hex(String color) { return Rgba.hex(color); }
    public static final Rgba TRANSPARENT = new Rgba(0, 0, 0, 0);

    /** Colours evenly spread, or {@link Stop}s made with {@link #stop}: gradient("to bottom", a, b); gradient("5px", a, b) ends 5 pixels down. */
    public static Paint gradient(String to, Paint... paints) {
        var stops = new Stop[paints.length];
        for (var i = 0; i < stops.length; i++) stops[i] = new Stop(paints[i], -1);
        return new Gradient(to, stops);
    }
    public static Paint gradient(String to, Stop... stops) { return new Gradient(to, stops); }
    public static Stop stop(Paint paint, double at) { return new Stop(paint, at); }

    public static Decl background_color(Paint... layers) { return new Colors(layers); }
    public static Decl background_insets(Box... layers) { return new Insets(layers); }
    public static Decl background_insets(double... layers) { return new Insets(boxes(layers)); }
    public static Decl background_radius(Box... layers) { return new Radius(layers); }
    public static Decl background_radius(double... layers) { return new Radius(boxes(layers)); }

    /** In em, as modena writes them: top right bottom left. */
    public static Decl padding(double top, double right, double bottom, double left) {
        return both("-fx-padding", "padding", Num.em(top) + " " + Num.em(right) + " " + Num.em(bottom) + " " + Num.em(left));
    }
    public static Decl padding(double all) { return both("-fx-padding", "padding", Num.em(all)); }

    public static Decl text_fill(Paint paint) { return new Painted("-fx-text-fill", null, "color", paint); }
    public static Decl prompt_text_fill(Paint paint) { return new Painted("-fx-prompt-text-fill", "::placeholder", "color", paint); }
    public static Decl highlight_fill(Paint paint) { return new Painted("-fx-highlight-fill", "::selection", "background-color", paint); }
    public static Decl highlight_text_fill(Paint paint) { return new Painted("-fx-highlight-text-fill", "::selection", "color", paint); }
    public static Decl opacity(double v) { return both("-fx-opacity", "opacity", Num.of(v)); }
    public static Decl cursor(String v) { return both("-fx-cursor", "cursor", v); }

    /** -fx-color: the colour a control is drawn from; borders, body, text and marks follow it. */
    public static Decl color(Look look) { return new Context(look, Look.COLOR, null); }
    /** Web only: -fx-color inside a control whose own -fx-base is {@code on}, as a default button's hover. */
    public static Decl color(Look look, Look on) { return new Context(look, Look.COLOR, on); }
    /** -fx-base for one control: everything in it is drawn from this colour. */
    public static Decl base(Look look) { return new Context(look, Look.BASE, null); }
    /** -fx-background: what a row or window is drawn on; the text on it follows. */
    public static Decl background(Look look) { return new Context(look, Look.BACKGROUND, null); }

    public static Decl both(String fx, String web, String value) { return new Plain(fx, web, value); }
    /** Only for JavaFX, where the web needs nothing. */
    public static Decl only_fx(String property, String value) { return new Plain(property, null, value); }
    /** Only for the web, to bring the browser's element to where a JavaFX region starts. */
    public static Decl only_web(String property, String value) { return new Plain(null, property, value); }

    private static Box[] boxes(double... all) {
        var b = new Box[all.length];
        for (var i = 0; i < b.length; i++) b[i] = Box.box(all[i]);
        return b;
    }
}
