package jfx2web;

/** Which cell of a table is being edited: only one at a time. */
final class ColumnEditing<R> {
    private final ColumnView<R, ?> view;
    private ColumnCell<R, ?> edited;

    ColumnEditing(ColumnView<R, ?> view) { this.view = view; }

    void started(ColumnCell<R, ?> cell) {
        if (edited != null && edited != cell) edited.cancelEdit();
        edited = cell;
    }

    /** Edits the first cell of the row that has an editor: Enter and F2. */
    boolean start(int row) {
        if (row < 0) return false;
        for (var column : view.leaves) {
            var cell = cellAt(row, column);
            if (cell == null || !cell.keyboardEditable()) continue;
            cell.startEdit();
            if (cell.isEditing()) return true;
        }
        return false;
    }

    void start(int row, TableColumnBase<?, ?> column) {
        view.flow.reveal(row);
        var cell = cellAt(row, column);
        if (cell != null) cell.startEdit();
    }

    @SuppressWarnings("unchecked")
    private ColumnCell<R, ?> cellAt(int index, TableColumnBase<?, ?> column) {
        var at = view.leaves.indexOf(column);
        for (var row : view.flow.cells) if (row.getIndex() == index && at >= 0) return (ColumnCell<R, ?>) row.getChildrenUnmodifiable().get(at);
        return null;
    }
}
