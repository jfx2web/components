package jfx2web;

import luvx.mutable.MutableElement_I;

/** One cell of a table row. Override {@link #updateItem} as in JavaFX; it follows the column's observable value of the row. */
public class TableCell<S, T> extends ColumnCell<S, T> {
    TableRow<S> tableRow;

    public TableCell() { getStyleClass().add("table-cell"); }

    @Override boolean plain() { return getClass() == TableCell.class; }

    @Override protected MutableElement_I<?> render() { return cell(); }

    public final TableColumn<S, T> getTableColumn() { return (TableColumn<S, T>) column; }
    public final TableRow<S> getTableRow() { return tableRow; }
    public final TableView<S> getTableView() { return (TableView<S>) view; }
}
