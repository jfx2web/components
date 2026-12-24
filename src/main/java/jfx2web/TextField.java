package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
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
        return input(inputType(), Bind.attr("placeholder", promptText), Bind.value(text), oninput(e -> text.set(e.value())),
            onkeydown(e -> { if ("Enter".equals(e.key())) fire(); }));
    }

    public void fire() {
        var handler = onAction.get();
        if (handler != null && !isDisable()) handler.handle(new ActionEvent(this, null));
    }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
