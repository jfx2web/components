package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.value.ChangeListener;
import luvml.DomEvent;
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
    void show(TreeItem<T> next) {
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
    void shape() {
        if (element == null || treeItem == null) return;
        var level = treeView.level(treeItem);
        var leaf = treeItem.isLeaf();
        Dom.style(element, "--fx-level", String.valueOf(level));
        Dom.word(element, "data-fx", "leaf", leaf);
        Dom.word(element, "data-fx", "expanded", !leaf && treeItem.isExpanded());
        Dom.word(element, "data-fx", "collapsed", !leaf && !treeItem.isExpanded());
        Dom.attr(element, "aria-level", String.valueOf(level + 1));
        Dom.attr(element, "aria-expanded", leaf ? null : String.valueOf(treeItem.isExpanded()));
    }

    @Override
    protected MutableElement_I<?> render() {
        return states(div(attr("role", "treeitem"), div(class_("tree-disclosure-node"), div(class_("arrow")), onclick(this::disclose), ondblclick(e -> e.stopPropagation())), content(),
            onclick(e -> { if (treeView != null) RowInput.click(treeView, treeView.getSelectionModel(), getIndex(), e); }), ondblclick(() -> toggle())));
    }

    private void disclose(DomEvent e) {
        e.stopPropagation();
        toggle();
        treeView.requestFocus();
    }

    private void toggle() { if (treeItem != null && !treeItem.isLeaf()) treeItem.setExpanded(!treeItem.isExpanded()); }

    public final TreeItem<T> getTreeItem() { return treeItem; }
    public final TreeView<T> getTreeView() { return treeView; }
}
