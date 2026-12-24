package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;

import jfx2web.css.Rule;

/** What JavaFX's content display and text overrun do to the graphic and text of a labeled control, on the web only. */
public final class LabeledContentCss {
    private LabeledContentCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(null, "[data-fx~=\"cd-graphic-only\"] > .text, [data-fx~=\"cd-text-only\"] > .graphic", only_web("display", "none")),
            rule(null, "[data-fx~=\"cd-center\"] > .graphic, [data-fx~=\"cd-center\"] > .text", only_web("grid-area", "1 / 1"), only_web("place-self", "center")),
            rule(null, "[data-fx~=\"overrun-ellipsis\"] > .text, [data-fx~=\"overrun-clip\"] > .text",
                only_web("overflow", "hidden"), only_web("white-space", "nowrap"), only_web("min-width", "0")),
            rule(null, "[data-fx~=\"overrun-ellipsis\"] > .text", only_web("text-overflow", "ellipsis"))
        };
    }
}
