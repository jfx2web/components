package rating;

import static luvsfx.Fx.*;
import static luvsfx.Look.*;
import static luvsfx.Rule.rule;

import luvsfx.Rule;

/** The colours are JavaFX's own names, so the stars follow the theme's base colour. */
final class RatingCss {
    private RatingCss() {}

    static final String POP = "@keyframes rating-pop{50%{scale:1.25}}.rating>.star[data-fx~=full]{animation:rating-pop .2s}";

    static Rule[] rules() {
        return new Rule[] {
            rule(".rating", only_web("display", "inline-flex"), only_web("align-items", "center"), only_web("gap", "4px")),
            rule(".rating > .star", background_color(TEXT_BOX_BORDER), only_web("width", "20px"), only_web("height", "20px"),
                only_web("clip-path", "polygon(50% 0, 63% 36%, 100% 38%, 71% 60%, 81% 96%, 50% 75%, 19% 96%, 29% 60%, 0 38%, 37% 36%)")),
            rule(".rating > .star:full", background_color(ACCENT)),
            rule(".rating:focused", only_web("outline", "2px solid var(--fx-focus-color)"), only_web("outline-offset", "3px")),
            rule(".rating:disabled", opacity(0.4))
        };
    }
}
