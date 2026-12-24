package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/** A labeled control the user fires: runs its onAction handler. */
public abstract class ButtonBase extends Labeled {
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");

    protected ButtonBase(String text) { super(text); }

    public void fire() {
        var handler = onAction.get();
        if (handler != null && !isDisable()) handler.handle(new ActionEvent(this, null));
    }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
