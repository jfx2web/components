package luvmlfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import luvsfx.modena.TextInputCss;

/** A control the user types into: its text follows the typing, and setting the text changes what is shown. */
public abstract class TextInputControl extends Control {
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final StringProperty promptText = new SimpleStringProperty(this, "promptText", "");

    protected TextInputControl() {
        getStyleClass().add("text-input");
        Theme.needs("text-input", TextInputCss::rules);
    }

    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final StringProperty promptTextProperty() { return promptText; }
    public final String getPromptText() { return promptText.get(); }
    public final void setPromptText(String value) { promptText.set(value); }
}
