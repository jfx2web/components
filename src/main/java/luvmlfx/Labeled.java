package luvmlfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** A control that shows a text. */
public abstract class Labeled extends Control {
    final StringProperty text = new SimpleStringProperty(this, "text", "");

    protected Labeled(String text) { this.text.set(text); }

    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
}
