package luvsfx.modena;

import static luvsfx.Fx.*;
import static luvsfx.Rule.rule;

import luvsfx.Rule;

/** What JavaFX's content display and text overrun do to the graphic and text of a labeled control, on the web only. */
public final class LabeledContentCss {
    private LabeledContentCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(null, "[data-fx~=\"cd-graphic-only\"] > .text, [data-fx~=\"cd-text-only\"] > .graphic", only_web("display", "none")),
            rule(null, "[data-fx~=\"cd-center\"] > .graphic", only_web("position", "absolute")),
            rule(null, "[data-fx~=\"cd-center\"]", only_web("position", "relative")),
            rule(null, "[data-fx~=\"overrun-ellipsis\"] > .text, [data-fx~=\"overrun-clip\"] > .text",
                only_web("overflow", "hidden"), only_web("white-space", "nowrap"), only_web("min-width", "0")),
            rule(null, "[data-fx~=\"overrun-ellipsis\"] > .text", only_web("text-overflow", "ellipsis"))
        };
    }
}
