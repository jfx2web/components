package javafx.scene.control;

import jfx2web.Arrow;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.PopupDom;
import jfx2web.Theme;

import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Duration;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.SpinnerCss;
import jfx2web.modena.TextInputCss;
import org.teavm.jso.JSObject;

/**
 * A field stepped through the values of its {@link SpinnerValueFactory} by two arrows (held, they repeat) or the arrow
 * keys. Editable, what is typed is taken on Enter and when the field is left. The style classes place the arrows.
 */
public class Spinner<T> extends Control {
    public static final String
        STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL = "arrows-on-right-horizontal",
        STYLE_CLASS_ARROWS_ON_LEFT_VERTICAL = "arrows-on-left-vertical",
        STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL = "arrows-on-left-horizontal",
        STYLE_CLASS_SPLIT_ARROWS_VERTICAL = "split-arrows-vertical",
        STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL = "split-arrows-horizontal";

    final ObjectProperty<SpinnerValueFactory<T>> valueFactory = new SimpleObjectProperty<>(this, "valueFactory");
    final ReadOnlyObjectWrapper<T> value = new ReadOnlyObjectWrapper<>(this, "value");
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", false);
    final TextField editor = new TextField();
    private final Arrow up, down;

    public Spinner() {
        getStyleClass().add("spinner");
        Theme.needs("text-input", TextInputCss::rules);
        Theme.needs("spinner", SpinnerCss::rules);
        up = new Arrow("increment-arrow-button", "increment-arrow", "increment", () -> { requestFocus(); increment(); }).repeating();
        down = new Arrow("decrement-arrow-button", "decrement-arrow", "decrement", () -> { requestFocus(); decrement(); }).repeating();
        getChildren().addAll(editor, up, down);
        valueFactory.addListener((o, was, now) -> {
            value.unbind();
            if (now != null) value.bind(now.value);
            else value.set(null);
            showValue();
        });
        value.addListener((o, was, now) -> showValue());
        editor.web_whenShown(this::listenEditor);
    }

    @SuppressWarnings("unchecked")
    public Spinner(int min, int max, int initialValue) {
        this();
        setValueFactory((SpinnerValueFactory<T>) new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, initialValue));
    }

    @SuppressWarnings("unchecked")
    public Spinner(int min, int max, int initialValue, int amountToStepBy) {
        this();
        setValueFactory((SpinnerValueFactory<T>) new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, initialValue, amountToStepBy));
    }

    @SuppressWarnings("unchecked")
    public Spinner(double min, double max, double initialValue) {
        this();
        setValueFactory((SpinnerValueFactory<T>) new SpinnerValueFactory.DoubleSpinnerValueFactory(min, max, initialValue));
    }

    @SuppressWarnings("unchecked")
    public Spinner(double min, double max, double initialValue, double amountToStepBy) {
        this();
        setValueFactory((SpinnerValueFactory<T>) new SpinnerValueFactory.DoubleSpinnerValueFactory(min, max, initialValue, amountToStepBy));
    }

    public Spinner(ObservableList<T> items) {
        this();
        setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(items));
    }

    public Spinner(SpinnerValueFactory<T> valueFactory) {
        this();
        setValueFactory(valueFactory);
    }

    private void listenEditor(JSObject el) {
        Dom.flag(el, "readOnly", !isEditable());
        editable.addListener((o, was, now) -> Dom.flag(el, "readOnly", !now));
        PopupDom.listen(el, "blur", e -> commitValue());
    }

    private void showValue() {
        var factory = getValueFactory();
        var now = value.get();
        editor.setText(now == null ? "" : factory.getConverter() == null ? String.valueOf(now) : factory.getConverter().toString(now));
    }

    /** Takes what is typed as the value; text that is no value gives way to the value in force. */
    public void commitValue() {
        var factory = getValueFactory();
        if (!isEditable() || factory == null || factory.getConverter() == null) return;
        try {
            var typed = factory.getConverter().fromString(editor.getText());
            if (typed != null) factory.setValue(typed);
        } catch (IllegalArgumentException notAValue) {
            // the text goes back to the value below
        }
        showValue();
    }

    public void cancelEdit() { showValue(); }

    public void increment() { increment(1); }

    public void increment(int steps) {
        if (getValueFactory() == null) return;
        commitValue();
        getValueFactory().increment(steps);
    }

    public void decrement() { decrement(1); }

    public void decrement(int steps) {
        if (getValueFactory() == null) return;
        commitValue();
        getValueFactory().decrement(steps);
    }

    private boolean across() {
        var classes = getStyleClass();
        return classes.contains(STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL) || classes.contains(STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL)
            || classes.contains(STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL);
    }

    private boolean key(String key) {
        var across = across();
        if (key.equals(across ? "ArrowRight" : "ArrowUp")) increment();
        else if (key.equals(across ? "ArrowLeft" : "ArrowDown")) decrement();
        else if (key.equals("Enter") && isEditable()) commitValue();
        else if (key.equals("Escape") && isEditable()) cancelEdit();
        else return false;
        return true;
    }

    @Override public void requestFocus() { editor.requestFocus(); }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(web_childrenFragment(), Bind.element("spinner", el ->
            PopupDom.listen(el, "keydown", e -> { if (!isDisable() && key(PopupDom.key(e))) PopupDom.prevent(e); })));
    }

    public final TextField getEditor() { return editor; }
    public final ObjectProperty<SpinnerValueFactory<T>> valueFactoryProperty() { return valueFactory; }
    public final SpinnerValueFactory<T> getValueFactory() { return valueFactory.get(); }
    public final void setValueFactory(SpinnerValueFactory<T> v) { valueFactory.set(v); }
    public final ReadOnlyObjectProperty<T> valueProperty() { return value.getReadOnlyProperty(); }
    public final T getValue() { return value.get(); }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean v) { editable.set(v); }
    public final Duration getInitialDelay() { return up.initialDelay; }
    public final void setInitialDelay(Duration v) { up.initialDelay = down.initialDelay = v; }
    public final Duration getRepeatDelay() { return up.repeatDelay; }
    public final void setRepeatDelay(Duration v) { up.repeatDelay = down.repeatDelay = v; }
}
