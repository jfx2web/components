package javafx.scene.control.cell;

import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import jfx2web.CellText;

import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

/** A list cell edited in a text field: Enter commits, Esc or leaving the field cancels. */
public class TextFieldListCell<T> extends ListCell<T> {
    private final CellText<T> editor;

    public TextFieldListCell() { this(null); }

    public TextFieldListCell(StringConverter<T> converter) {
        editor = new CellText<>(converter);
        getStyleClass().add("text-field-list-cell");
    }

    public static Callback<ListView<String>, ListCell<String>> forListView() { return forListView(new DefaultStringConverter()); }

    public static <T> Callback<ListView<T>, ListCell<T>> forListView(StringConverter<T> converter) { return list -> new TextFieldListCell<>(converter); }

    @Override
    public void startEdit() {
        if (isEditing()) return;
        super.startEdit();
        if (isEditing()) editor.start(this, getListView());
    }

    @Override
    public void cancelEdit() {
        if (!isEditing()) return;
        super.cancelEdit();
        editor.show(this, getItem(), isEmpty());
    }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        editor.show(this, item, empty);
    }

    public final StringConverter<T> getConverter() { return editor.converter; }
    public final void setConverter(StringConverter<T> converter) { editor.converter = converter; }
}
