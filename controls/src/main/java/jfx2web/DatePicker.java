package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.time.LocalDate;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Callback;
import javafx.util.StringConverter;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.DatePickerCss;
import jfx2web.modena.TextInputCss;
import org.teavm.jso.JSObject;

/**
 * A field for a date, typed or picked in a calendar. Typed text is taken on Enter and when the field is left. F4 opens
 * the calendar; in it the arrows move by day and week, PageUp and PageDown by month, Enter picks, Esc closes.
 */
public class DatePicker extends ComboBoxBase<LocalDate> {
    final BooleanProperty showWeekNumbers = new SimpleBooleanProperty(this, "showWeekNumbers", false);
    final ObjectProperty<Callback<DatePicker, DateCell>> dayCellFactory = new SimpleObjectProperty<>(this, "dayCellFactory");
    final ObjectProperty<StringConverter<LocalDate>> converter =
        new SimpleObjectProperty<>(this, "converter", new Converter<>(Dates::format, Dates::parse));
    final TextField editor = new TextField();
    private DatePickerContent content;

    public DatePicker() { this(null); }

    public DatePicker(LocalDate localDate) {
        getStyleClass().add("date-picker");
        Theme.needs("text-input", TextInputCss::rules);
        Theme.needs("date-picker", DatePickerCss::rules);
        setEditable(true);
        value.set(localDate);
        editor.promptText.bind(promptText);
        getChildren().add(editor);
        value.addListener((o, was, now) -> {
            showValue();
            if (content != null && now != null && popup.isShowing()) content.month(now);
        });
        converter.addListener((o, was, now) -> showValue());
        editor.whenShown(this::listenEditor);
        showValue();
    }

    private void listenEditor(JSObject el) {
        Dom.flag(el, "readOnly", !isEditable());
        editable.addListener((o, was, now) -> Dom.flag(el, "readOnly", !now));
        PopupDom.listen(el, "blur", e -> commitValue());
        PopupDom.listen(el, "keydown", e -> { if (PopupDom.key(e).equals("Enter")) commitValue(); });
    }

    private void showValue() { editor.setText(getConverter().toString(getValue())); }

    /** Takes what is typed as the date; text that is no date gives way to the value in force. */
    public void commitValue() {
        if (!isEditable() || value.isBound()) return;
        var text = editor.getText();
        if (!text.equals(getConverter().toString(getValue()))) {
            try {
                value.set(getConverter().fromString(text));
            } catch (RuntimeException notADate) {
                // any converter's refusal (java.time's is not an IllegalArgumentException) leaves the value
            }
        }
        showValue();
    }

    @Override
    void prepare() {
        if (content == null) {
            content = new DatePickerContent(this);
            holder.getChildren().add(content);
        }
        commitValue();
        content.month(getValue() != null ? getValue() : Dates.today());
    }

    @Override void shown() { content.focusStart(); }

    @Override boolean keeps(JSObject target) { return isEditable() && PopupDom.contains(editor.element(), target); }

    @Override public void requestFocus() { editor.requestFocus(); }

    @Override
    protected MutableElement_I<?> render() {
        return div(Bind.pseudoClass("editable", editable), Bind.pseudoClass("showing", popup.showingProperty()), Bind.attr("aria-expanded", popup.showingProperty()),
            childrenFragment(), span(class_("arrow-button"), span(class_("arrow"))), Bind.element("date", this::listen));
    }

    public final TextField getEditor() { return editor; }
    public final BooleanProperty showWeekNumbersProperty() { return showWeekNumbers; }
    public final boolean isShowWeekNumbers() { return showWeekNumbers.get(); }
    public final void setShowWeekNumbers(boolean v) { showWeekNumbers.set(v); }
    public final ObjectProperty<Callback<DatePicker, DateCell>> dayCellFactoryProperty() { return dayCellFactory; }
    public final Callback<DatePicker, DateCell> getDayCellFactory() { return dayCellFactory.get(); }
    public final void setDayCellFactory(Callback<DatePicker, DateCell> v) { dayCellFactory.set(v); }
    public final ObjectProperty<StringConverter<LocalDate>> converterProperty() { return converter; }
    public final StringConverter<LocalDate> getConverter() { return converter.get(); }
    public final void setConverter(StringConverter<LocalDate> v) { converter.set(v); }
}
