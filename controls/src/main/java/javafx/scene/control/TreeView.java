package javafx.scene.control;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import jfx2web.Bind;
import jfx2web.Live;
import jfx2web.RowInput;
import jfx2web.Theme;
import jfx2web.TreeRows;
import jfx2web.VirtualFlow;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Callback;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.TreeViewCss;

/**
 * A tree of {@link TreeItem}s. The expanded items are its rows, and only those in sight are in the page. A click selects,
 * the arrow or a double click opens and closes; with the focus, keys as in {@link ListView}, Left closes or goes to the
 * parent, Right opens or goes to the first child.
 */
public class TreeView<T> extends Control {
    final ObjectProperty<TreeItem<T>> root = new SimpleObjectProperty<>(this, "root");
    final BooleanProperty showRoot = new SimpleBooleanProperty(this, "showRoot", true);
    final ObjectProperty<Callback<TreeView<T>, TreeCell<T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final DoubleProperty fixedCellSize = new SimpleDoubleProperty(this, "fixedCellSize", Region.USE_COMPUTED_SIZE);
    final TreeRows<T> tree = new TreeRows<>(root, showRoot);
    final MultipleSelectionModel<TreeItem<T>> selection = new MultipleSelectionModel<>(() -> tree.rows);
    final VirtualFlow<TreeItem<T>, TreeCell<T>> flow = new VirtualFlow<>(() -> tree.rows, this::newCell, (cell, item) -> cell.web_show(item), this::mark, "div");

    public TreeView() {
        getStyleClass().add("tree-view");
        Theme.needs("tree-view", TreeViewCss::rules);
        tree.watch(selection, flow::update, flow::mark);
        selection.web_changed = flow::mark;
        selection.web_reveal = flow::reveal;
        cellFactory.addListener((o, was, now) -> flow.rebuild());
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
    }

    public TreeView(TreeItem<T> root) {
        this();
        setRoot(root);
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(attr("tabindex", "0"), attr("role", "tree"),
            styleAttr("flex-direction:column;min-width:0;min-height:0"),
            div(class_("virtual-flow"), styleAttr("overflow:auto;flex:1 1 auto;min-height:0"), onscroll(() -> flow.scrolled()), Bind.element("rows", flow::attach)),
            onkeydown(this::key));
    }

    private void key(DomEvent e) {
        if (!tree.sideKey(e)) RowInput.key(selection, tree.rows.size(), flow.page(), e);
    }

    private TreeCell<T> newCell() {
        var factory = cellFactory.get();
        var cell = factory == null ? new TreeCell<T>() : factory.call(this);
        cell.treeView = this;
        web_hold(cell);
        return cell;
    }

    @Override public List<? extends Node> web_inside() { return flow.cells; }

    private void mark(TreeCell<T> cell) {
        cell.web_selected.set(selection.isSelected(cell.getIndex()));
        cell.web_rowFocused.set(selection.web_focus == cell.getIndex() && (cell.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
        Live.create(cell);
        cell.web_shape();
    }

    /** The row an item is in, -1 when an ancestor is closed. */
    public int getRow(TreeItem<T> item) { return tree.rows.indexOf(item); }
    public TreeItem<T> getTreeItem(int row) { return row < 0 || row >= tree.rows.size() ? null : tree.rows.get(row); }
    public int getExpandedItemCount() { return tree.rows.size(); }
    public void scrollTo(int index) { flow.scrollTo(index); }
    public void refresh() { flow.refresh(); }

    public final MultipleSelectionModel<TreeItem<T>> getSelectionModel() { return selection; }
    public final ObjectProperty<TreeItem<T>> rootProperty() { return root; }
    public final TreeItem<T> getRoot() { return root.get(); }
    public final void setRoot(TreeItem<T> value) { root.set(value); }
    public final BooleanProperty showRootProperty() { return showRoot; }
    public final boolean isShowRoot() { return showRoot.get(); }
    public final void setShowRoot(boolean value) { showRoot.set(value); }
    public final ObjectProperty<Callback<TreeView<T>, TreeCell<T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<TreeView<T>, TreeCell<T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<TreeView<T>, TreeCell<T>> value) { cellFactory.set(value); }
    public final DoubleProperty fixedCellSizeProperty() { return fixedCellSize; }
    public final double getFixedCellSize() { return fixedCellSize.get(); }
    public final void setFixedCellSize(double value) { fixedCellSize.set(value); }
}
