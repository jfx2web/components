package jfx2web;

import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

import javafx.beans.value.ChangeListener;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** A {@link TextFormatter} at work on its field. A field without one carries none of this. */
public final class Formatting<V> {
    private final TextInputControl field;
    private final TextFormatter<V> formatter;
    private final ChangeListener<V> shown = (o, was, now) -> show(now);

    public Formatting(TextInputControl field, TextFormatter<V> formatter) {
        this.field = field;
        this.formatter = formatter;
        if (formatter.web_converter == null) return;
        formatter.valueProperty().addListener(shown);
        show(formatter.getValue());
        field.web_whenShown(el -> {
            PopupDom.listen(el, "blur", e -> commit());
            PopupDom.listen(el, "keydown", e -> { if (PopupDom.key(e).equals("Enter") && !field.web_isMultiline()) commit(); });
        });
    }

    TextFormatter<V> formatter() { return formatter; }

    public void detach() { formatter.valueProperty().removeListener(shown); }

    private void show(V value) {
        if (formatter.web_converter != null) field.web_text.set(value == null ? "" : formatter.web_converter.toString(value));
    }

    /** The value the text stands for; a text that is no value gives way to the value in force. */
    public void commit() {
        if (formatter.web_converter == null) return;
        try {
            var read = formatter.web_converter.fromString(field.getText());
            if (!formatter.valueProperty().isBound()) formatter.setValue(read);
        } catch (RuntimeException notAValue) {
            // the text goes back to the value below
        }
        show(formatter.getValue());
    }

    /** What the user typed, as the filter lets it through; the input is made to show it. */
    public void typed(String now) {
        var change = formatter.web_filtered(TextFormatter.Change.between(field.getText(), now, caret(field.web_element())));
        var text = change == null ? field.getText() : change.getControlNewText();
        field.web_text.set(text);
        if (!text.equals(now)) write(field.web_element(), text, change == null ? -1 : change.getAnchor(), change == null ? -1 : change.getCaretPosition());
    }

    public String filtered(String value) {
        var change = formatter.web_filtered(TextFormatter.Change.between(field.getText(), value, value.length()));
        return change == null ? field.getText() : change.getControlNewText();
    }

    @JSBody(params = {"el"}, script = "return el.selectionStart === null ? el.value.length : el.selectionStart;")
    private static native int caret(JSObject el);

    /** A refused change keeps the caret where it was before the typing. */
    @JSBody(params = {"el", "text", "anchor", "caret"}, script = "var at = el.selectionStart - (el.value.length - text.length); el.value = text;"
        + "if (el.selectionStart === null) return; var a = anchor < 0 ? Math.max(0, at) : anchor; var c = caret < 0 ? a : caret;"
        + "el.setSelectionRange(Math.min(a, c), Math.max(a, c), c < a ? 'backward' : 'forward');")
    private static native void write(JSObject el, String text, int anchor, int caret);
}
