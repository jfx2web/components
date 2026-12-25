package javafx.scene.control.cell;

import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import jfx2web.CellText;

import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

/** A cell edited in a text field: Enter commits, Esc or leaving the field cancels. */
public class TextFieldTreeTableCell<S, T> extends TreeTableCell<S, T> {
    private final CellText<T> editor;

    public TextFieldTreeTableCell() { this(null); }

    public TextFieldTreeTableCell(StringConverter<T> converter) {
        editor = new CellText<>(converter);
        getStyleClass().add("text-field-tree-table-cell");
    }

    public static <S> Callback<TreeTableColumn<S, String>, TreeTableCell<S, String>> forTreeTableColumn() { return forTreeTableColumn(new DefaultStringConverter()); }

    public static <S, T> Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>> forTreeTableColumn(StringConverter<T> converter) { return column -> new TextFieldTreeTableCell<>(converter); }

    @Override
    public void startEdit() {
        if (isEditing()) return;
        super.startEdit();
        if (isEditing()) editor.start(this, getTreeTableView());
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
