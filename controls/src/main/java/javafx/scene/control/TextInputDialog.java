package javafx.scene.control;

import jfx2web.DialogParts;

/** Asks for a line of text: the result is what was typed, or nothing if cancelled. */
public class TextInputDialog extends Dialog<String> {
    private final TextField field;
    private final String defaultValue;

    public TextInputDialog() { this(""); }

    public TextInputDialog(String defaultValue) {
        this.defaultValue = defaultValue;
        field = new TextField(defaultValue == null ? "" : defaultValue);
        DialogParts.ask(this, "text-input-dialog", field);
        setResultConverter(type -> type.getButtonData() == ButtonBar.ButtonData.OK_DONE ? field.getText() : null);
    }

    public final TextField getEditor() { return field; }
    public final String getDefaultValue() { return defaultValue; }
}
