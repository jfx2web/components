package luvmlfx;

import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** A text: a span. */
public class Label extends Labeled {
    public Label() { this(""); }

    public Label(String text) {
        super(text);
        getStyleClass().add("label");
    }

    @Override
    protected MutableElement_I<?> render() { return span(Bind.text(text)); }
}
