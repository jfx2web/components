package jfx2web;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import luvsfx.Palette;
import luvsfx.Rule;

/**
 * JavaFX's modena look, for the controls a page uses: {@code Theme.modena()} once, before or after the scene is shown.
 * {@code Theme.modena("#3a3f44")} draws everything from another base colour, as -fx-base does, and may be called again to
 * change it. A page that never calls it carries no theme and styles the controls with its own CSS; with it, the page's
 * own rules still win.
 */
public final class Theme {
    private static final Map<String, Supplier<Rule[]>> USED = new LinkedHashMap<>();
    private static Skin skin;

    private Theme() {}

    static Palette palette() { return skin instanceof SheetSkin s ? s.palette : Palette.MODENA; }

    public static void modena() { use(Palette.MODENA); }
    public static void modena(String base) { use(Palette.of(base, "#0096c9", "#039ed3")); }

    public static void use(Palette palette) {
        skin = new SheetSkin(palette);
        for (var rules : USED.values()) skin.add(rules);
    }

    /** Called by each control for its own module; the module is in the bundle only when a control that names it is. */
    static void needs(String module, Supplier<Rule[]> rules) {
        if (USED.putIfAbsent(module, rules) == null && skin != null) skin.add(rules);
    }
}
