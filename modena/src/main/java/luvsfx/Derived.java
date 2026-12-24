package luvsfx;

/** derive(a looked-up colour, 20%). On the web a mix with black or white, so it follows the colour wherever that changes (hover, pressed). */
record Derived(Paint from, double by) implements Paint {
    @Override public String fx() { return "derive(" + from.fx() + ", " + Num.of(by * 100) + "%)"; }

    @Override public String web(Palette p) {
        var k = from instanceof Look look ? p.color(look).step(by) : by;
        return "color-mix(in srgb, " + (k > 0 ? "white " : "black ") + Num.of(Math.abs(k) * 100) + "%, " + from.web(p) + ")";
    }
}
