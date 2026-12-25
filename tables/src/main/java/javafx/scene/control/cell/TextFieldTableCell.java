package javafx.scene.control.cell;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import jfx2web.CellText;

import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

/** A cell edited in a text field: Enter commits, Esc or leaving the field cancels. */
public class TextFieldTableCell<S, T> extends TableCell<S, T> {
    private final CellText<T> editor;

    public TextFieldTableCell() { this(null); }

    public TextFieldTableCell(StringConverter<T> converter) {
        editor = new CellText<>(converter);
        getStyleClass().add("text-field-table-cell");
    }

    public static <S> Callback<TableColumn<S, String>, TableCell<S, String>> forTableColumn() { return forTableColumn(new DefaultStringConverter()); }

    public static <S, T> Callback<TableColumn<S, T>, TableCell<S, T>> forTableColumn(StringConverter<T> converter) { return column -> new TextFieldTableCell<>(converter); }

    @Override
    public void startEdit() {
        if (isEditing()) return;
        super.startEdit();
        if (isEditing()) editor.start(this, getTableView());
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
