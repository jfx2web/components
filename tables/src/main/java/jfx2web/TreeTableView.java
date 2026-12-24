package jfx2web;

import java.util.Comparator;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvml.DomEvent;
import jfx2web.modena.TreeTableViewCss;

/**
 * A table of a tree: the header, sorting, widths and editing of {@link TableView}, the rows and keys of {@link TreeView}.
 * The arrow and indent are in the tree column, the first visible one unless {@link #setTreeColumn} says otherwise.
 * Sorting orders every item's children where they are; children added later are sorted at the next {@link #sort}.
 */
public class TreeTableView<S> extends ColumnView<TreeItem<S>, TreeTableColumn<S, ?>> {
    final ObjectProperty<TreeItem<S>> root = new SimpleObjectProperty<>(this, "root");
    final BooleanProperty showRoot = new SimpleBooleanProperty(this, "showRoot", true);
    final ObjectProperty<TreeTableColumn<S, ?>> treeColumn = new SimpleObjectProperty<>(this, "treeColumn");
    final ObjectProperty<Callback<TreeTableView<S>, TreeTableRow<S>>> rowFactory = new SimpleObjectProperty<>(this, "rowFactory");
    final TreeRows<S> tree = new TreeRows<>(root, showRoot);

    public TreeTableView() {
        getStyleClass().add("tree-table-view");
        Theme.needs("tree-table-view", TreeTableViewCss::rules);
        tree.watch(selection, () -> {
            flow.update();
            emptied();
        }, flow::mark);
        root.addListener((o, was, now) -> sorting.apply());
        flow.emptyRows = new EmptyRows(false, false);
        treeColumn.addListener((o, was, now) -> flow.rebuild());
        rowFactory.addListener((o, was, now) -> flow.rebuild());
        emptied();
    }

    public TreeTableView(TreeItem<S> root) {
        this();
        setRoot(root);
    }

    @Override ObservableList<TreeItem<S>> rowItems() { return tree.rows; }
    @Override String role() { return "treegrid"; }
    @Override void keys(DomEvent e) { if (!tree.sideKey(e)) super.keys(e); }

    @Override
    TreeTableRow<S> newRow() {
        var factory = rowFactory.get();
        var row = factory == null ? new TreeTableRow<S>() : factory.call(this);
        row.columns(this);
        return row;
    }

    @SuppressWarnings("unchecked")
    @Override void fill(IndexedCell<?> row, TreeItem<S> item) { ((TreeTableRow<S>) row).show(item); }

    @SuppressWarnings("unchecked")
    @Override
    void marked(IndexedCell<?> row) {
        Live.create(row);
        ((TreeTableRow<S>) row).shape();
    }

    @Override
    void applySort(Comparator<TreeItem<S>> comparator) {
        if (comparator == null || getRoot() == null) return;
        tree.held = true;
        sortUnder(getRoot(), comparator);
        tree.held = false;
        tree.reshaped();
    }

    private void sortUnder(TreeItem<S> item, Comparator<TreeItem<S>> comparator) {
        if (item.getChildren().isEmpty()) return;
        FXCollections.sort(item.getChildren(), comparator);
        for (var child : item.getChildren()) sortUnder(child, comparator);
    }

    /** The row an item is in, -1 when an ancestor is closed. */
    public int getRow(TreeItem<S> item) { return tree.rows.indexOf(item); }
    public TreeItem<S> getTreeItem(int row) { return row < 0 || row >= tree.rows.size() ? null : tree.rows.get(row); }
    public int getExpandedItemCount() { return tree.rows.size(); }

    /** Edits a cell, scrolling to its row. */
    public void edit(int row, TreeTableColumn<S, ?> column) { editing.start(row, column); }

    public final ObjectProperty<TreeItem<S>> rootProperty() { return root; }
    public final TreeItem<S> getRoot() { return root.get(); }
    public final void setRoot(TreeItem<S> value) { root.set(value); }
    public final BooleanProperty showRootProperty() { return showRoot; }
    public final boolean isShowRoot() { return showRoot.get(); }
    public final void setShowRoot(boolean value) { showRoot.set(value); }
    public final ObjectProperty<TreeTableColumn<S, ?>> treeColumnProperty() { return treeColumn; }
    public final TreeTableColumn<S, ?> getTreeColumn() { return treeColumn.get(); }
    public final void setTreeColumn(TreeTableColumn<S, ?> value) { treeColumn.set(value); }
    public final ObjectProperty<Callback<TreeTableView<S>, TreeTableRow<S>>> rowFactoryProperty() { return rowFactory; }
    public final Callback<TreeTableView<S>, TreeTableRow<S>> getRowFactory() { return rowFactory.get(); }
    public final void setRowFactory(Callback<TreeTableView<S>, TreeTableRow<S>> value) { rowFactory.set(value); }
}
