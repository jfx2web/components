package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** A one-line text input. */
public class TextField extends TextInputControl {
    public TextField() { this(""); }

    public TextField(String text) {
        this.text.set(text);
        getStyleClass().add("text-field");
    }

    @Override
    protected MutableElement_I<?> render() {
        return input(typeText(), Bind.attr("placeholder", promptText), Bind.value(text), oninput(e -> text.set(e.value())));
    }
}
