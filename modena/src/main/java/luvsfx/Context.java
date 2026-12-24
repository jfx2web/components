package luvsfx;

/**
 * Sets -fx-base, -fx-color or -fx-background. JavaFX works out what follows from it; on the web the rule carries those
 * values, worked out here. {@code on} is the base in force around it when that is not the theme's: the hover of a default
 * button starts from the default button's colour. JavaFX finds that by itself, so such a rule is only for the web.
 */
record Context(Look to, Look which, Look on) implements Decl {
    @Override public void fx(Out out) { if (on == null) out.set(which.fx(), to.fx()); }

    @Override public void web(Out out, Palette p) {
        var around = on == null ? p : p.withBase(p.color(on));
        var now = switch (which) {
            case BASE -> around.withBase(around.color(to));
            case COLOR -> around.withColor(around.color(to));
            default -> around.withBackground(around.color(to));
        };
        for (var look : Look.values()) if (which == Look.BASE || look.group == which.group) out.set(look.property(), now.value(look));
    }
}
