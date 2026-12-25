package javafx.scene.control;

/** A cell of a {@link TreeTableView} by its row and column. */
public class TreeTablePosition<S, T> extends TablePositionBase<TreeTableColumn<S, T>> {
    private final TreeTableView<S> table;

    public TreeTablePosition(TreeTableView<S> table, int row, TreeTableColumn<S, T> column) {
        super(row, column);
        this.table = table;
    }

    @Override public int getColumn() { return table == null || getTableColumn() == null ? -1 : table.getVisibleLeafColumns().indexOf(getTableColumn()); }
    public final TreeTableView<S> getTreeTableView() { return table; }
}
