package javafx.scene.control;

import jfx2web.Disclosure;
import jfx2web.RowInput;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.value.ChangeListener;
import luvx.mutable.MutableElement_I;

/** A row of a {@link TreeView}: the disclosure arrow, the indent of its level, and what {@link #updateItem} shows. */
public class TreeCell<T> extends IndexedCell<T> {
    TreeView<T> treeView;
    TreeItem<T> treeItem;
    private final ChangeListener<T> follow = (o, was, now) -> { if (treeItem != null && o == treeItem.value) updateItem(now, false); };

    public TreeCell() { getStyleClass().add("tree-cell"); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (getClass() != TreeCell.class) return;
        setText(empty || item == null ? "" : String.valueOf(item));
        setGraphic(null);
        if (!empty && treeItem != null) setGraphic(treeItem.getGraphic());
    }

    /** Shows this item of the tree, or nothing. */
    void web_show(TreeItem<T> next) {
        if (treeItem != null) treeItem.value.removeListener(follow);
        treeItem = next;
        if (next == null) {
            updateItem(null, true);
            return;
        }
        next.value.addListener(follow);
        updateItem(next.getValue(), false);
    }

    /** How deep the item is and whether it is open, after either may have changed. */
    void web_shape() {
        if (web_element() != null && treeItem != null) Disclosure.shape(web_element(), treeItem, treeView.tree.level(treeItem));
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return web_states(div(attr("role", "treeitem"), Disclosure.arrow(() -> {
            Disclosure.toggle(treeItem);
            treeView.requestFocus();
        }), web_content(), onclick(e -> { if (treeView != null) RowInput.click(treeView, treeView.getSelectionModel(), getIndex(), e); }),
            ondblclick(() -> Disclosure.toggle(treeItem))));
    }

    public final TreeItem<T> getTreeItem() { return treeItem; }
    public final TreeView<T> getTreeView() { return treeView; }
}
