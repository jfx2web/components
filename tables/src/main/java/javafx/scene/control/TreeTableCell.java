package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.ColumnCell;
import jfx2web.Disclosure;
import jfx2web.Dom;
import jfx2web.Live;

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

    @Override public boolean web_plain() { return getClass() == TreeTableCell.class; }

    @Override
    public Frag_I<?> web_lead() {
        if (!tree) return frags();
        return frags(Disclosure.arrow(() -> {
            Disclosure.toggle(treeTableRow.treeItem);
            web_view.requestFocus();
        }), span(class_("tree-graphic"), Bind.element("tree-graphic", el -> graphicBox = el)));
    }

    void web_graphic(TreeItem<S> item) {
        if (graphicBox == null || item.getGraphic() == shown) return;
        shown = item.getGraphic();
        Dom.clear(graphicBox);
        if (shown != null) Dom.append(graphicBox, Live.create(shown));
    }

    @Override protected MutableElement_I<?> web_render() { return web_cell(); }

    public final TreeTableColumn<S, T> getTableColumn() { return (TreeTableColumn<S, T>) web_column; }
    public final TreeTableRow<S> getTableRow() { return treeTableRow; }
    public final TreeTableView<S> getTreeTableView() { return (TreeTableView<S>) web_view; }
}
