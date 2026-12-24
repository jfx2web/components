package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** What a {@link Tooltip} shows. */
final class TooltipBox extends Labeled {
    TooltipBox() {
        super("");
        getStyleClass().add("tooltip");
    }

    @Override
    protected MutableElement_I<?> render() { return div(attr("role", "tooltip"), content()); }
}
