package javafx.scene.control;

import jfx2web.Waiting;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/** A labeled control the user fires: runs its onAction handler. */
public abstract class ButtonBase extends Labeled {
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");

    protected ButtonBase(String text) { super(text); }

    @Override protected boolean web_baseChangesStates() { return true; }

    public void fire() { Waiting.run(() -> web_act(onAction.get())); }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
