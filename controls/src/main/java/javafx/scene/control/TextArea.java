package javafx.scene.control;

import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.TextAreaCss;

/** A text input of several lines. */
public class TextArea extends TextInputControl {
    final IntegerProperty prefRowCount = new SimpleIntegerProperty(this, "prefRowCount", 4);

    public TextArea() { this(""); }

    public TextArea(String text) {
        this.web_text.set(text);
        getStyleClass().add("text-area");
        Theme.needs("text-area", TextAreaCss::rules);
    }

    private BooleanProperty wrapText;
    private IntegerProperty prefColumnCount;

    @Override public boolean web_isMultiline() { return true; }

    /** Without it a long line scrolls sideways, as in JavaFX. */
    public final BooleanProperty wrapTextProperty() {
        if (wrapText == null) {
            wrapText = new SimpleBooleanProperty(this, "wrapText");
            wrapText.addListener((o, was, now) -> { if (web_element() != null) Dom.attr(web_element(), "wrap", now ? "soft" : "off"); });
            web_whenShown(el -> Dom.attr(el, "wrap", wrapText.get() ? "soft" : "off"));
        }
        return wrapText;
    }
    public final boolean isWrapText() { return wrapText != null && wrapText.get(); }
    public final void setWrapText(boolean value) { wrapTextProperty().set(value); }
    public final IntegerProperty prefColumnCountProperty() {
        if (prefColumnCount == null) {
            prefColumnCount = new SimpleIntegerProperty(this, "prefColumnCount", 40);
            prefColumnCount.addListener((o, was, now) -> { if (web_element() != null) Dom.attr(web_element(), "cols", String.valueOf(now.intValue())); });
            web_whenShown(el -> Dom.attr(el, "cols", String.valueOf(prefColumnCount.get())));
        }
        return prefColumnCount;
    }
    public final int getPrefColumnCount() { return prefColumnCount == null ? 40 : prefColumnCount.get(); }
    public final void setPrefColumnCount(int value) { prefColumnCountProperty().set(value); }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> web_render() {
        return textarea(Bind.attr("placeholder", promptText), Bind.attr("rows", prefRowCount), Bind.value(web_text), oninput(e -> web_typed(e.value())));
    }

    public final IntegerProperty prefRowCountProperty() { return prefRowCount; }
    public final int getPrefRowCount() { return prefRowCount.get(); }
    public final void setPrefRowCount(int value) { prefRowCount.set(value); }
}
