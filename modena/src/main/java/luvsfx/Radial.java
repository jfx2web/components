package luvsfx;

/** A radial gradient that fills its layer. */
record Radial(Stop[] stops) implements Paint {
    @Override public boolean gradient() { return true; }

    @Override public String fx() {
        var b = new StringBuilder("radial-gradient(center 50% 50%, radius 50%");
        for (var s : stops) b.append(", ").append(s.paint().fx()).append(' ').append(Num.of(s.at() * 100)).append('%');
        return b.append(')').toString();
    }

    @Override public String web(Palette p) {
        var b = new StringBuilder("radial-gradient(closest-side");
        for (var s : stops) b.append(", ").append(s.paint().web(p)).append(' ').append(s.at() < 1 ? Num.of(s.at() * 100) + "%" : "calc(100% - 0.5px)");
        return b.append(", transparent 100%)").toString();
    }
}
