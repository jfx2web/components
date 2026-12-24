package jfx2web;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import luvx.Frag_I;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** One cell of a tree table row; in the tree column it carries the arrow and the TreeItem's graphic. */
public class TreeTableCell<S, T> extends ColumnCell<TreeItem<S>, T> {
    TreeTableRow<S> treeTableRow;
    boolean tree;
    private JSObject graphicBox;
    private Node shown;

    public TreeTableCell() { getStyleClass().add("tree-table-cell"); }

    @Override boolean plain() { return getClass() == TreeTableCell.class; }

    @Override
    Frag_I<?> lead() {
        if (!tree) return frags();
        return frags(Disclosure.arrow(() -> {
            Disclosure.toggle(treeTableRow.treeItem);
            view.requestFocus();
        }), span(class_("tree-graphic"), new OnAttach("tree-graphic", el -> graphicBox = el)));
    }

    void graphic(TreeItem<S> item) {
        if (graphicBox == null || item.getGraphic() == shown) return;
        shown = item.getGraphic();
        Dom.clear(graphicBox);
        if (shown != null) Dom.append(graphicBox, Live.create(shown));
    }

    @Override protected MutableElement_I<?> render() { return cell(); }

    public final TreeTableColumn<S, T> getTableColumn() { return (TreeTableColumn<S, T>) column; }
    public final TreeTableRow<S> getTableRow() { return treeTableRow; }
    public final TreeTableView<S> getTreeTableView() { return (TreeTableView<S>) view; }
}
