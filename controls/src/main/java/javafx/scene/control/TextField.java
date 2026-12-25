package javafx.scene.control;

import javafx.geometry.Pos;
import jfx2web.Bind;
import jfx2web.Dom;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import luvml.EnumAttribute;
import luvx.mutable.MutableElement_I;

/** A one-line text input. Enter runs its onAction handler. */
public class TextField extends TextInputControl {
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");

    public TextField() { this(""); }

    public TextField(String text) {
        this.web_text.set(text);
        getStyleClass().add("text-field");
    }

    @Override public boolean web_fillsWidth() { return true; }

    /** The input type a subclass shows. */
    protected EnumAttribute web_inputType() { return typeText(); }

    @Override
    protected MutableElement_I<?> web_render() {
        return input(web_inputType(), Bind.attr("placeholder", promptText), Bind.value(web_text), oninput(e -> web_typed(e.value())),
            onkeydown(e -> { if ("Enter".equals(e.key())) web_fire(); }));
    }

    /** How many characters wide the field asks to be. */
    public final IntegerProperty prefColumnCountProperty() {
        if (prefColumnCount == null) {
            prefColumnCount = new SimpleIntegerProperty(this, "prefColumnCount", 12);
            prefColumnCount.addListener((o, was, now) -> { if (web_element() != null) Dom.attr(web_element(), "size", String.valueOf(now.intValue())); });
            web_whenShown(el -> Dom.attr(el, "size", String.valueOf(prefColumnCount.get())));
        }
        return prefColumnCount;
    }
    public final int getPrefColumnCount() { return prefColumnCount == null ? 12 : prefColumnCount.get(); }
    public final void setPrefColumnCount(int value) { prefColumnCountProperty().set(value); }

    private IntegerProperty prefColumnCount;
    private ObjectProperty<Pos> alignment;

    public final ObjectProperty<Pos> alignmentProperty() {
        if (alignment == null) {
            alignment = new SimpleObjectProperty<>(this, "alignment", Pos.CENTER_LEFT);
            alignment.addListener((o, was, now) -> align());
            web_whenShown(el -> align());
        }
        return alignment;
    }
    private void align() {
        if (web_element() != null) Dom.style(web_element(), "text-align", switch (alignment.get().web_horizontal) { case "center" -> "center"; case "flex-end" -> "right"; default -> "left"; });
    }
    public final Pos getAlignment() { return alignment == null ? Pos.CENTER_LEFT : alignment.get(); }
    public final void setAlignment(Pos value) { alignmentProperty().set(value); }

    public void web_fire() { web_act(onAction.get()); }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
