package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import luvx.mutable.MutableElement_I;

/** A button: runs its onAction handler when clicked. */
public class Button extends Labeled {
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");

    public Button() { this(""); }

    public Button(String text) {
        super(text);
        getStyleClass().add("button");
    }

    @Override
    protected MutableElement_I<?> render() { return button(typeButton(), Bind.text(text), onclick(this::fire)); }

    public void fire() {
        var handler = onAction.get();
        if (handler != null && !isDisable()) handler.handle(new ActionEvent(this, null));
    }

    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
}
