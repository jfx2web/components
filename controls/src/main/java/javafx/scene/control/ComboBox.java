package javafx.scene.control;

import jfx2web.Bind;
import jfx2web.PopupDom;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Callback;
import javafx.util.StringConverter;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ComboBoxCss;
import org.teavm.jso.JSObject;

/**
 * A button (or, editable, a text field) with a list to choose from. onAction runs when the value changes.
 * Closed: Up and Down change the value; Enter, Space or F4 open the list. Open: the arrows move, Enter or Esc close.
 */
public class ComboBox<T> extends Control {
    final ListView<T> list = new ListView<>();
    final ObjectProperty<T> value = new SimpleObjectProperty<>(this, "value");
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", false);
    final StringProperty promptText = new SimpleStringProperty(this, "promptText", "");
    final IntegerProperty visibleRowCount = new SimpleIntegerProperty(this, "visibleRowCount", 10);
    final ObjectProperty<StringConverter<T>> converter = new SimpleObjectProperty<>(this, "converter");
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");
    private final PopupControl popup;
    private TextField editor;
    private SingleSelectionModel<T> selection;

    public ComboBox() {
        getStyleClass().addAll("combo-box-base", "combo-box");
        Theme.needs("combo-box", ComboBoxCss::rules);
        var holder = new Slot("combo-box-popup");
        holder.getChildren().add(list);
        popup = new PopupControl(holder);
        value.addListener((o, was, now) -> {
            show(now);
            if (onAction.get() != null) onAction.get().handle(new ActionEvent(this, null));
        });
        editable.addListener((o, was, now) -> show(getValue()));
        promptText.addListener((o, was, now) -> show(getValue()));
        list.cellFactory.addListener((o, was, now) -> show(getValue()));
        list.getSelectionModel().selectedItemProperty().addListener((o, was, now) -> { if (now != null && !value.isBound()) value.set(now); });
        show(null);
    }

    public ComboBox(ObservableList<T> items) {
        this();
        setItems(items);
    }

    public final SingleSelectionModel<T> getSelectionModel() {
        if (selection == null) selection = SingleSelectionModel.web_of(this::getItems, value);
        return selection;
    }

    /** The value in the button or the editor. */
    private void show(T now) {
        if (now == null || !getItems().contains(now)) list.getSelectionModel().clearSelection();
        else if (list.getSelectionModel().getSelectedItem() != now) list.getSelectionModel().select(now);
        if (isEditable()) {
            getEditor().setText(now == null ? "" : converter.get() == null ? String.valueOf(now) : converter.get().toString(now));
            getChildren().setAll(editor);
            return;
        }
        var factory = list.getCellFactory();
        var cell = factory == null ? new ListCell<T>() : factory.call(list);
        cell.updateItem(now, now == null);
        if (now == null) cell.setText(getPromptText());
        getChildren().setAll(cell);
    }

    /** The text field of an editable combo box; what is typed becomes the value on Enter or when the field is left. */
    public final TextField getEditor() {
        if (editor == null) {
            editor = new TextField();
            editor.promptText.bind(promptText);
            editor.web_whenShown(el -> PopupDom.listen(el, "blur", e -> commit()));
        }
        return editor;
    }

    @SuppressWarnings("unchecked")
    private void commit() {
        if (!isEditable()) return;
        var text = editor.getText();
        if (text.isEmpty() && getValue() == null) return;
        value.set(converter.get() == null ? (T) text : converter.get().fromString(text));
    }

    public void show() {
        if (web_element() == null || isDisable()) return;
        popup.web_open(this, true, el -> {
            var rows = Math.max(1, getVisibleRowCount());
            var row = list.flow.cells.isEmpty() ? 0 : PopupDom.height(list.flow.cells.get(0).web_element());
            if (row > 0) list.setMaxHeight(row * rows + 2);
            PopupDom.placeBy(el, web_element(), "BOTTOM", 0, 0, true);
            list.flow.resized();
            list.flow.reveal(list.getSelectionModel().getSelectedIndex());
        });
    }

    public void hide() { popup.hide(); }

    private void toggle() {
        if (popup.isShowing()) hide();
        else show();
    }

    @Override public void requestFocus() {
        if (isEditable()) getEditor().requestFocus();
        else super.requestFocus();
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(Bind.attr("tabindex", editable.or(disableProperty()).map(x -> x ? "-1" : "0")), attr("role", "combobox"),
            Bind.pseudoClass("editable", editable), Bind.pseudoClass("showing", popup.showingProperty()), Bind.attr("aria-expanded", popup.showingProperty()),
            web_childrenFragment(), span(class_("arrow-button"), span(class_("arrow"))), Bind.element("combo", this::listen));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            if (isDisable() || isEditable() && PopupDom.contains(editor.web_element(), PopupDom.target(e))) return;
            requestFocus();
            toggle();
        });
        PopupDom.listen(el, "keydown", e -> { if (key(PopupDom.key(e))) PopupDom.prevent(e); });
        popup.root.web_whenShown(box -> {
            PopupDom.listen(box, "mousedown", e -> PopupDom.prevent(e));
            PopupDom.listen(box, "click", e -> {
                if (!PopupDom.within(PopupDom.target(e), ".list-cell[data-fx~=filled]")) return;
                hide();
                requestFocus();
            });
        });
    }

    private boolean key(String key) {
        var open = popup.isShowing();
        var selection = list.getSelectionModel();
        switch (key) {
            case "ArrowDown" -> { if (selection.getSelectedIndex() < 0) selection.selectFirst(); else selection.selectNext(); }
            case "ArrowUp" -> selection.selectPrevious();
            case "Home" -> { if (!open) return false; selection.selectFirst(); }
            case "End" -> { if (!open) return false; selection.selectLast(); }
            case "F4" -> toggle();
            case " " -> { if (isEditable()) return false; toggle(); }
            case "Enter" -> {
                if (open) hide();
                else if (isEditable()) commit();
                else show();
            }
            case "Escape" -> { if (!open) return false; hide(); }
            case "Tab" -> { hide(); return false; }
            default -> { return false; }
        }
        return true;
    }

    public final ObservableList<T> getItems() { return list.getItems(); }
    public final void setItems(ObservableList<T> items) {
        list.setItems(items);
        show(getValue());
    }
    public final ObjectProperty<ObservableList<T>> itemsProperty() { return list.itemsProperty(); }
    public final ObjectProperty<T> valueProperty() { return value; }
    public final T getValue() { return value.get(); }
    public final void setValue(T v) { value.set(v); }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean v) { editable.set(v); }
    public final StringProperty promptTextProperty() { return promptText; }
    public final String getPromptText() { return promptText.get(); }
    public final void setPromptText(String v) { promptText.set(v); }
    public final IntegerProperty visibleRowCountProperty() { return visibleRowCount; }
    public final int getVisibleRowCount() { return visibleRowCount.get(); }
    public final void setVisibleRowCount(int v) { visibleRowCount.set(v); }
    public final ObjectProperty<StringConverter<T>> converterProperty() { return converter; }
    public final void setConverter(StringConverter<T> v) { converter.set(v); }
    public final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() { return list.cellFactoryProperty(); }
    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> v) { list.setCellFactory(v); }
    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final void setOnAction(EventHandler<ActionEvent> v) { onAction.set(v); }
    public final ReadOnlyBooleanProperty showingProperty() { return popup.showingProperty(); }
    public final boolean isShowing() { return popup.isShowing(); }
}
