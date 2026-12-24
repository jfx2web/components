package jfx2web;

/** What a column's cellValueFactory is given; JavaFX's TableColumn.CellDataFeatures. */
public final class CellDataFeatures<S, T> {
    final TableView<S> tableView;
    final TableColumn<S, T> tableColumn;
    final S value;

    CellDataFeatures(TableView<S> tableView, TableColumn<S, T> tableColumn, S value) {
        this.tableView = tableView;
        this.tableColumn = tableColumn;
        this.value = value;
    }

    public S getValue() { return value; }
    public TableColumn<S, T> getTableColumn() { return tableColumn; }
    public TableView<S> getTableView() { return tableView; }
}
