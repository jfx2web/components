package javafx.scene.control;

import javafx.scene.text.Font;
import jfx2web.Dom;
import jfx2web.FieldDom;
import jfx2web.Formatting;
import jfx2web.Theme;

import javafx.beans.property.*;
import jfx2web.modena.TextInputCss;

/** A control the user types into: its text follows the typing, and setting the text changes what is shown. */
public abstract class TextInputControl extends Control {
    public final StringProperty web_text = new SimpleStringProperty(this, "text", "");
    final StringProperty promptText = new SimpleStringProperty(this, "promptText", "");
    private BooleanProperty editable;
    private ObjectProperty<Font> font;
    private ObjectProperty<TextFormatter<?>> textFormatter;
    Formatting<?> formatting;

    protected TextInputControl() {
        getStyleClass().add("text-input");
        Theme.needs("text-input", TextInputCss::rules);
    }

    public boolean web_isMultiline() { return false; }
    @Override public boolean web_ownWidth() { return true; }
    @Override public boolean web_ownHeight() { return web_isMultiline() || super.web_ownHeight(); }

    /** What the input or textarea holds after the user changed it. */
    void web_typed(String value) {
        if (formatting == null) web_text.set(value);
        else formatting.typed(value);
    }

    public final StringProperty textProperty() { return web_text; }
    public final String getText() { return web_text.get(); }
    public final void setText(String value) { web_text.set(formatting == null ? value : formatting.filtered(value == null ? "" : value)); }
    public final StringProperty promptTextProperty() { return promptText; }
    public final String getPromptText() { return promptText.get(); }
    public final void setPromptText(String value) { promptText.set(value); }
    public final int getLength() { return getText() == null ? 0 : getText().length(); }
    public void clear() { setText(""); }
    public void appendText(String more) { setText(getText() + more); }
    public void insertText(int at, String more) { setText(getText().substring(0, at) + more + getText().substring(at)); }
    public void deleteText(int start, int end) { setText(getText().substring(0, start) + getText().substring(end)); }
    public void replaceText(int start, int end, String with) { setText(getText().substring(0, start) + with + getText().substring(end)); }
    public void selectAll() { web_whenShown(FieldDom::selectAll); }
    public void positionCaret(int at) { web_whenShown(el -> FieldDom.caret(el, at)); }

    public final BooleanProperty editableProperty() {
        if (editable == null) {
            editable = new SimpleBooleanProperty(this, "editable", true);
            editable.addListener((o, was, now) -> { if (web_element() != null) Dom.flag(web_element(), "readOnly", !now); });
            web_whenShown(el -> Dom.flag(el, "readOnly", !editable.get()));
        }
        return editable;
    }
    public final boolean isEditable() { return editable == null || editable.get(); }
    public final void setEditable(boolean value) { editableProperty().set(value); }

    public final ObjectProperty<Font> fontProperty() {
        if (font == null) {
            font = new SimpleObjectProperty<>(this, "font", Font.getDefault());
            font.addListener((o, was, now) -> { if (web_element() != null) Dom.style(web_element(), "font", now.web_css()); });
            web_whenShown(el -> Dom.style(el, "font", font.get().web_css()));
        }
        return font;
    }
    public final Font getFont() { return font == null ? Font.getDefault() : font.get(); }
    public final void setFont(Font value) { fontProperty().set(value); }

    public final ObjectProperty<TextFormatter<?>> textFormatterProperty() {
        if (textFormatter == null) {
            textFormatter = new SimpleObjectProperty<>(this, "textFormatter");
            textFormatter.addListener((o, was, now) -> {
                if (formatting != null) formatting.detach();
                formatting = now == null ? null : new Formatting<>(this, now);
            });
        }
        return textFormatter;
    }
    public final TextFormatter<?> getTextFormatter() { return textFormatter == null ? null : textFormatter.get(); }
    public final void setTextFormatter(TextFormatter<?> value) { textFormatterProperty().set(value); }

    public void commitValue() { if (formatting != null) formatting.commit(); }
    public void cancelEdit() { if (formatting != null) formatting.commit(); }
}
