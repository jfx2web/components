package jfx2web;

/** What a tree table column's cellValueFactory is given; JavaFX's TreeTableColumn.CellDataFeatures. */
public final class TreeTableCellDataFeatures<S, T> {
    final TreeTableView<S> treeTableView;
    final TreeTableColumn<S, T> treeTableColumn;
    final TreeItem<S> value;

    TreeTableCellDataFeatures(TreeTableView<S> treeTableView, TreeTableColumn<S, T> treeTableColumn, TreeItem<S> value) {
        this.treeTableView = treeTableView;
        this.treeTableColumn = treeTableColumn;
        this.value = value;
    }

    public TreeItem<S> getValue() { return value; }
    public TreeTableColumn<S, T> getTreeTableColumn() { return treeTableColumn; }
    public TreeTableView<S> getTreeTableView() { return treeTableView; }
}
