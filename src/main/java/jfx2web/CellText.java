package jfx2web;

import javafx.util.StringConverter;

/** The text field editor of the TextField cells. Enter commits; Esc and leaving the field cancel. */
final class CellText<T> {
    StringConverter<T> converter;

    CellText(StringConverter<T> converter) { this.converter = converter; }

    private String of(T item) { return item == null ? "" : converter == null ? String.valueOf(item) : converter.toString(item); }

    void start(Cell<T> cell, Node view) {
        if (converter == null) throw new IllegalStateException("a text field cell needs a StringConverter to be edited");
        var field = new TextField(of(cell.getItem()));
        cell.setText("");
        cell.setGraphic(field);
        field.setOnAction(e -> {
            cell.commitEdit(converter.fromString(field.getText()));
            view.requestFocus();
        });
        CellDom.editor(field.element(), () -> {
            cell.cancelEdit();
            view.requestFocus();
        }, () -> { if (cell.getGraphic() == field) cell.cancelEdit(); });
        CellDom.focusAll(field.element());
    }

    /** Shows the text again: after the editor, or for another item. */
    void show(Cell<T> cell, T item, boolean empty) {
        if (cell.isEditing()) return;
        cell.setText(empty ? "" : of(item));
        cell.setGraphic(null);
    }
}
