package javafx.scene.control;

import java.util.function.UnaryOperator;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.StringConverter;

/**
 * Decides what a text input accepts and what value its text stands for, as in JavaFX. The filter sees what is typed and
 * what {@code setText} sets (not a change made on textProperty itself); the value is read from the text on Enter and when
 * the field is left.
 */
public class TextFormatter<V> {
    public final StringConverter<V> web_converter;
    private final UnaryOperator<Change> filter;
    private final ObjectProperty<V> value = new SimpleObjectProperty<>(this, "value");

    public TextFormatter(UnaryOperator<Change> filter) { this(null, null, filter); }
    public TextFormatter(StringConverter<V> converter) { this(converter, null, null); }
    public TextFormatter(StringConverter<V> converter, V defaultValue) { this(converter, defaultValue, null); }

    public TextFormatter(StringConverter<V> converter, V defaultValue, UnaryOperator<Change> filter) {
        this.web_converter = converter;
        this.filter = filter;
        value.set(defaultValue);
    }

    /** The text a change leaves, after the filter: the text as it was if the filter refuses. */
    public Change web_filtered(Change change) {
        if (filter == null) return change;
        var out = filter.apply(change);
        return out == null ? null : out;
    }

    public final StringConverter<V> getValueConverter() { return web_converter; }
    public final UnaryOperator<Change> getFilter() { return filter; }
    public final ObjectProperty<V> valueProperty() { return value; }
    public final V getValue() { return value.get(); }
    public final void setValue(V v) { value.set(v); }

    /** One change of the text: what was there, the range that is replaced, the text put there, and the caret after it. */
    public static final class Change implements Cloneable {
        private final String control;
        private int start, end, caret, anchor;
        private String text;

        Change(String control, int start, int end, String text, int caret) {
            this.control = control;
            this.start = start;
            this.end = end;
            this.text = text;
            this.caret = this.anchor = caret;
        }

        /** The change that turns one text into the other, with the caret where the input put it. */
        public static Change between(String was, String now, int caret) {
            var from = 0;
            while (from < was.length() && from < now.length() && was.charAt(from) == now.charAt(from)) from++;
            var tail = 0;
            while (tail < was.length() - from && tail < now.length() - from
                && was.charAt(was.length() - 1 - tail) == now.charAt(now.length() - 1 - tail)) tail++;
            return new Change(was, from, was.length() - tail, now.substring(from, now.length() - tail), caret);
        }

        public String getControlText() { return control; }
        public String getControlNewText() { return control.substring(0, start) + text + control.substring(end); }
        public String getText() { return text; }
        public int getRangeStart() { return start; }
        public int getRangeEnd() { return end; }
        public int getCaretPosition() { return caret; }
        public int getAnchor() { return anchor; }
        public boolean isContentChange() { return start != end || !text.isEmpty(); }
        public boolean isAdded() { return !text.isEmpty(); }
        public boolean isDeleted() { return start != end; }
        public boolean isReplaced() { return isAdded() && isDeleted(); }

        public void setText(String value) { text = value; }

        public void setRange(int from, int to) {
            start = from;
            end = to;
        }

        public void setCaretPosition(int position) { caret = position; }
        public void setAnchor(int position) { anchor = position; }

        public void selectRange(int newAnchor, int newCaret) {
            anchor = newAnchor;
            caret = newCaret;
        }
    }
}
