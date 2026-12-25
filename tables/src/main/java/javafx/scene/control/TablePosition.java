package javafx.scene.control;

/** A cell of a {@link TableView} by its row and column. */
public class TablePosition<S, T> extends TablePositionBase<TableColumn<S, T>> {
    private final TableView<S> table;

    public TablePosition(TableView<S> table, int row, TableColumn<S, T> column) {
        super(row, column);
        this.table = table;
    }

    @Override public int getColumn() { return table == null || getTableColumn() == null ? -1 : table.getVisibleLeafColumns().indexOf(getTableColumn()); }
    public final TableView<S> getTableView() { return table; }
}
