package luvsfx;

/** modena's bubble: a radial gradient from the bubble's fill lightened to the fill darkened. */
public record BubbleFill(Rgba fill) implements Paint {
    static Paint of(Paint fill) { return new BubbleFill(Palette.MODENA.color(fill)); }
    @Override public String fx() { return fill.css(); }
    @Override public boolean gradient() { return true; }
    @Override public String web(Palette p) { return "radial-gradient(80% 80% at 50% 50%, " + fill.derive(0.2).css() + ", " + fill.derive(-0.3).css() + ")"; }
}
