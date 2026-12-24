package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import luvx.mutable.MutableElement_I;
import luvsfx.modena.TextAreaCss;

/** A text input of several lines. */
public class TextArea extends TextInputControl {
    final IntegerProperty prefRowCount = new SimpleIntegerProperty(this, "prefRowCount", 4);

    public TextArea() { this(""); }

    public TextArea(String text) {
        this.text.set(text);
        getStyleClass().add("text-area");
        Theme.needs("text-area", TextAreaCss::rules);
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> render() {
        return textarea(Bind.attr("placeholder", promptText), Bind.attr("rows", prefRowCount), Bind.value(text), oninput(e -> text.set(e.value())));
    }

    public final IntegerProperty prefRowCountProperty() { return prefRowCount; }
    public final int getPrefRowCount() { return prefRowCount.get(); }
    public final void setPrefRowCount(int value) { prefRowCount.set(value); }
}
