package jfx2web;

import static luvml.A.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import jfx2web.modena.ComboBoxCss;
import org.teavm.jso.JSObject;

/** A value chosen in a popup, as the date picker and the colour picker do. onAction runs when the value changes. */
public abstract class ComboBoxBase<T> extends Control {
    final ObjectProperty<T> value = new SimpleObjectProperty<>(this, "value");
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", false);
    final StringProperty promptText = new SimpleStringProperty(this, "promptText", "");
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");
    final PopupControl popup;
    /** What floats; the subclass puts its content in it before the first showing. */
    final Slot holder = new Slot("field-popup");

    ComboBoxBase() {
        getStyleClass().add("combo-box-base");
        Theme.needs("combo-box", ComboBoxCss::rules);
        popup = new PopupControl(holder);
        value.addListener((o, was, now) -> { if (onAction.get() != null) onAction.get().handle(new ActionEvent(this, null)); });
        holder.whenShown(el -> PopupDom.listen(el, "keydown", e -> {
            if (!PopupDom.key(e).equals("Escape")) return;
            PopupDom.prevent(e);
            hide();
            requestFocus();
        }));
    }

    /** Fills or refreshes the popup's content, before it opens. */
    abstract void prepare();

    /** Moves the focus into the content once it is open. */
    void shown() { }

    public void show() {
        if (element() == null || isDisable() || popup.isShowing()) return;
        prepare();
        popup.open(this, true, el -> PopupDom.placeBy(el, element(), "BOTTOM", 0, 0, false));
        shown();
    }

    public void hide() { popup.hide(); }

    final void toggle() {
        if (popup.isShowing()) hide();
        else show();
    }

    /** The clicks and keys of the control itself; {@code inField} says whether the event is in a text field that keeps its own. */
    final void listen(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            if (isDisable() || keeps(PopupDom.target(e))) return;
            requestFocus();
            toggle();
        });
        PopupDom.listen(el, "keydown", e -> { if (!isDisable() && key(PopupDom.key(e), keeps(PopupDom.target(e)))) PopupDom.prevent(e); });
    }

    boolean keeps(JSObject target) { return false; }

    private boolean key(String key, boolean inField) {
        switch (key) {
            case "F4" -> toggle();
            case " " -> { if (inField) return false; toggle(); }
            case "Enter" -> { if (inField) return false; toggle(); }
            case "Escape" -> { if (!popup.isShowing()) return false; hide(); }
            case "Tab" -> { hide(); return false; }
            default -> { return false; }
        }
        return true;
    }

    public final ObjectProperty<T> valueProperty() { return value; }
    public final T getValue() { return value.get(); }
    public final void setValue(T v) { value.set(v); }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean v) { editable.set(v); }
    public final StringProperty promptTextProperty() { return promptText; }
    public final String getPromptText() { return promptText.get(); }
    public final void setPromptText(String v) { promptText.set(v); }
    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> v) { onAction.set(v); }
    public final ReadOnlyBooleanProperty showingProperty() { return popup.showingProperty(); }
    public final boolean isShowing() { return popup.isShowing(); }
}
