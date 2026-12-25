package javafx.scene.control;

import jfx2web.PopupDom;
import jfx2web.Slot;
import jfx2web.Theme;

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
    public final ObjectProperty<T> web_value = new SimpleObjectProperty<>(this, "value");
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", false);
    final StringProperty promptText = new SimpleStringProperty(this, "promptText", "");
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");
    final PopupControl popup;
    /** What floats; the subclass puts its content in it before the first showing. */
    final Slot holder;

    ComboBoxBase() {
        this(new Slot("field-popup"));
        holder.web_whenShown(el -> PopupDom.listen(el, "keydown", e -> {
            if (!PopupDom.key(e).equals("Escape")) return;
            PopupDom.prevent(e);
            hide();
            requestFocus();
        }));
    }

    ComboBoxBase(Slot holder) {
        this.holder = holder;
        getStyleClass().add("combo-box-base");
        Theme.needs("combo-box", ComboBoxCss::rules);
        popup = new PopupControl(holder);
        web_value.addListener((o, was, now) -> {
            web_changed(now);
            if (onAction.get() != null) onAction.get().handle(new ActionEvent(this, null));
        });
    }

    /** The new value, before the app hears of it. */
    void web_changed(T now) { }

    /** Fills or refreshes the popup's content, before it opens. */
    abstract void web_prepare();

    /** Moves the focus into the content once it is open. */
    void web_shown() { }

    public void show() {
        if (web_element() == null || isDisable() || popup.isShowing()) return;
        web_prepare();
        popup.web_open(this, true, el -> PopupDom.placeBy(el, web_element(), "BOTTOM", 0, 0, false));
        web_shown();
    }

    public void hide() { popup.hide(); }

    final void web_toggle() {
        if (popup.isShowing()) hide();
        else show();
    }

    /** The clicks and keys of the control itself; {@code inField} says whether the event is in a text field that keeps its own. */
    final void web_listen(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            if (isDisable() || web_keeps(PopupDom.target(e))) return;
            requestFocus();
            web_toggle();
        });
        PopupDom.listen(el, "keydown", e -> { if (!isDisable() && key(PopupDom.key(e), web_keeps(PopupDom.target(e)))) PopupDom.prevent(e); });
    }

    boolean web_keeps(JSObject target) { return false; }

    private boolean key(String key, boolean inField) {
        switch (key) {
            case "F4" -> web_toggle();
            case " " -> { if (inField) return false; web_toggle(); }
            case "Enter" -> { if (inField) return false; web_toggle(); }
            case "Escape" -> { if (!popup.isShowing()) return false; hide(); }
            case "Tab" -> { hide(); return false; }
            default -> { return false; }
        }
        return true;
    }

    public final ObjectProperty<T> valueProperty() { return web_value; }
    public final T getValue() { return web_value.get(); }
    public final void setValue(T v) { web_value.set(v); }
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
