package luvmlfx;

import java.util.function.Supplier;
import luvsfx.Palette;
import luvsfx.Rule;
import luvsfx.Sheet;

/** The theme's style element: the palette, then the rules of each control as it is first used. */
final class SheetSkin implements Skin {
    final Palette palette;

    SheetSkin(Palette palette) {
        this.palette = palette;
        Dom.sheet(Sheet.root(palette), true);
    }

    @Override public void add(Supplier<Rule[]> rules) { Dom.sheet(Sheet.sheet(rules.get()).web(palette), false); }
}
