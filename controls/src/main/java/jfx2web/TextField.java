package jfx2web;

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
        this.text.set(text);
        getStyleClass().add("text-field");
    }

    @Override protected boolean fillsWidth() { return true; }

    /** The input type a subclass shows. */
    protected EnumAttribute inputType() { return typeText(); }

    @Override
    protected MutableElement_I<?> render() {
        return input(inputType(), Bind.attr("placeholder", promptText), Bind.value(text), oninput(e -> typed(e.value())),
            onkeydown(e -> { if ("Enter".equals(e.key())) fire(); }));
    }

    /** How many characters wide the field asks to be. */
    public final IntegerProperty prefColumnCountProperty() {
        if (prefColumnCount == null) {
            prefColumnCount = new SimpleIntegerProperty(this, "prefColumnCount", 12);
            prefColumnCount.addListener((o, was, now) -> { if (element() != null) Dom.attr(element(), "size", String.valueOf(now.intValue())); });
            whenShown(el -> Dom.attr(el, "size", String.valueOf(prefColumnCount.get())));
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
            whenShown(el -> align());
        }
        return alignment;
    }
    private void align() {
        if (element() != null) Dom.style(element(), "text-align", switch (alignment.get().horizontal) { case "center" -> "center"; case "flex-end" -> "right"; default -> "left"; });
    }
    public final Pos getAlignment() { return alignment == null ? Pos.CENTER_LEFT : alignment.get(); }
    public final void setAlignment(Pos value) { alignmentProperty().set(value); }

    public void fire() { act(onAction.get()); }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
