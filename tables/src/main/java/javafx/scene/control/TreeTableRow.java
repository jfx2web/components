package javafx.scene.control;

import jfx2web.Disclosure;
import jfx2web.RowInput;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import luvx.mutable.MutableElement_I;

/** A row of a {@link TreeTableView}, one {@link TreeTableCell} per column. A rowFactory may override {@link #updateItem}, calling super. */
public class TreeTableRow<S> extends IndexedCell<S> {
    TreeTableView<S> treeTableView;
    TreeItem<S> treeItem;
    private final List<TreeTableCell<S, ?>> cells = new ArrayList<>();
    private final ChangeListener<S> follow = (o, was, now) -> { if (treeItem != null && o == treeItem.value) web_show(treeItem); };

    public TreeTableRow() { getStyleClass().add("tree-table-row-cell"); }

    @Override protected String web_naturalDisplay() { return "flex"; }

    void web_columns(TreeTableView<S> view) {
        treeTableView = view;
        var leaves = view.getVisibleLeafColumns();
        var tree = view.getTreeColumn() != null ? view.getTreeColumn() : leaves.isEmpty() ? null : leaves.get(0);
        for (var column : leaves) add(column, column == tree);
    }

    private <T> void add(TreeTableColumn<S, T> column, boolean tree) {
        var factory = column.getCellFactory();
        var cell = factory == null ? new TreeTableCell<S, T>() : factory.call(column);
        cell.web_column = column;
        cell.web_view = treeTableView;
        cell.treeTableRow = this;
        cell.tree = tree;
        cell.web_index.bind(web_index);
        cell.getStyleClass().addAll(column.getStyleClass());
        cells.add(cell);
        getChildren().add(cell);
    }

    /** Shows this item of the tree, or nothing. */
    void web_show(TreeItem<S> next) {
        if (treeItem != null) treeItem.value.removeListener(follow);
        treeItem = next;
        if (next != null) next.value.addListener(follow);
        updateItem(next == null ? null : next.getValue(), next == null);
    }

    @Override
    protected void updateItem(S item, boolean empty) {
        super.updateItem(item, empty);
        for (var cell : cells) cell.web_show(empty ? null : treeItem, empty);
    }

    void web_shape() {
        if (web_element() == null || treeItem == null) return;
        Disclosure.shape(web_element(), treeItem, treeTableView.tree.level(treeItem));
        for (var cell : cells) cell.web_graphic(treeItem);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return web_states(div(attr("role", "row"), styleAttr("display:flex;width:max-content;min-width:100%"), web_childrenFragment(), onclick(e -> {
            if (treeTableView != null) RowInput.click(treeTableView, treeTableView.getSelectionModel(), getIndex(), e);
        }), ondblclick(() -> Disclosure.toggle(treeItem))));
    }

    public final TreeItem<S> getTreeItem() { return treeItem; }
    public final TreeTableView<S> getTreeTableView() { return treeTableView; }
}
