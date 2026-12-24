package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import luvsfx.modena.TreeViewCss;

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
    /** The rows: every item whose ancestors are all expanded. */
    final ObservableList<TreeItem<T>> rows = FXCollections.observableArrayList();
    final MultipleSelectionModel<TreeItem<T>> selection = new MultipleSelectionModel<>(() -> rows);
    final VirtualFlow<TreeItem<T>, TreeCell<T>> flow = new VirtualFlow<>(() -> rows, this::newCell, (cell, item) -> cell.show(item), this::mark, "div");
    private final Runnable watcher = this::reshaped;

    public TreeView() {
        getStyleClass().add("tree-view");
        Theme.needs("tree-view", TreeViewCss::rules);
        root.addListener((o, was, now) -> {
            if (was != null) was.watchers.remove(watcher);
            if (now != null) now.watchers.add(watcher);
            selection.clearSelection();
            reshaped();
        });
        showRoot.addListener((o, was, now) -> reshaped());
        selection.changed = flow::mark;
        selection.reveal = flow::reveal;
        cellFactory.addListener((o, was, now) -> flow.rebuild());
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
    }

    public TreeView(TreeItem<T> root) {
        this();
        setRoot(root);
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        return div(attr("tabindex", "0"), attr("role", "tree"),
            styleAttr("flex-direction:column;min-width:0;min-height:0"),
            div(class_("virtual-flow"), styleAttr("overflow:auto;flex:1 1 auto;min-height:0"), onscroll(() -> flow.scrolled()), new OnAttach("rows", flow::attach)),
            onkeydown(this::key));
    }

    private void key(DomEvent e) {
        var at = selection.focus >= 0 && selection.focus < rows.size() ? rows.get(selection.focus) : null;
        var side = e.key().equals("ArrowLeft") ? -1 : e.key().equals("ArrowRight") ? 1 : 0;
        if (side == 0) {
            RowInput.key(selection, rows.size(), flow.page(), e);
            return;
        }
        e.preventDefault();
        if (at == null) return;
        var open = !at.isLeaf() && at.isExpanded();
        if (side < 0 && open) at.setExpanded(false);
        else if (side < 0 && getRow(at.getParent()) >= 0) selection.clearAndSelect(getRow(at.getParent()));
        else if (side > 0 && open) selection.clearAndSelect(selection.focus + 1);
        else if (side > 0 && !at.isLeaf()) at.setExpanded(true);
    }

    /** The rows after an item was opened or closed, or children came or went. A selected item that a closing hides gives its selection to what closed. */
    private void reshaped() {
        var top = getRoot();
        var next = new ArrayList<TreeItem<T>>();
        if (top != null) {
            if (isShowRoot()) add(next, top);
            else for (var child : top.getChildren()) add(next, child);
        }
        var closed = new ArrayList<TreeItem<T>>();
        for (var item : selection.getSelectedItems()) {
            TreeItem<T> under = null;
            for (var up = item.getParent(); up != null; up = up.getParent()) if (!up.isExpanded() && (up != top || isShowRoot())) under = up;
            if (under != null) closed.add(under);
        }
        rows.setAll(next);
        selection.follow(null);
        flow.update();
        selection.publish();
        for (var item : closed) if (getRow(item) >= 0) selection.select(getRow(item));
        flow.mark();
    }

    private void add(List<TreeItem<T>> to, TreeItem<T> item) {
        to.add(item);
        if (item.isExpanded()) for (var child : item.getChildren()) add(to, child);
    }

    int level(TreeItem<T> item) {
        var level = isShowRoot() ? 0 : -1;
        for (var up = item.getParent(); up != null; up = up.getParent()) level++;
        return Math.max(0, level);
    }

    private TreeCell<T> newCell() {
        var factory = cellFactory.get();
        var cell = factory == null ? new TreeCell<T>() : factory.call(this);
        cell.treeView = this;
        cell.owner = this;
        return cell;
    }

    @Override List<? extends Node> inside() { return flow.cells; }

    private void mark(TreeCell<T> cell) {
        cell.selected.set(selection.isSelected(cell.getIndex()));
        cell.rowFocused.set(selection.focus == cell.getIndex() && (cell.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
        Live.create(cell);
        cell.shape();
    }

    /** The row an item is in, -1 when an ancestor is closed. */
    public int getRow(TreeItem<T> item) { return rows.indexOf(item); }
    public TreeItem<T> getTreeItem(int row) { return row < 0 || row >= rows.size() ? null : rows.get(row); }
    public int getExpandedItemCount() { return rows.size(); }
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
