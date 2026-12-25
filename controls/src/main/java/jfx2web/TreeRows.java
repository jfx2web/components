package jfx2web;

import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.TreeItem;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvml.DomEvent;

/** A tree laid out as rows, for TreeView and TreeTableView: the expanded items, the selection over them, Left and Right. */
public final class TreeRows<T> {
    final ObjectProperty<TreeItem<T>> root;
    final BooleanProperty showRoot;
    public final ObservableList<TreeItem<T>> rows = FXCollections.observableArrayList();
    private final Runnable watcher = this::reshaped;
    private MultipleSelectionModel<TreeItem<T>> selection;
    private Runnable update, mark;
    /** True while the children are being sorted: one layout follows. */
    public boolean held;

    public TreeRows(ObjectProperty<TreeItem<T>> root, BooleanProperty showRoot) {
        this.root = root;
        this.showRoot = showRoot;
    }

    /** {@code update} brings the rows in the page up to date, {@code mark} marks them. */
    public void watch(MultipleSelectionModel<TreeItem<T>> model, Runnable update, Runnable mark) {
        this.selection = model;
        this.update = update;
        this.mark = mark;
        root.addListener((o, was, now) -> {
            if (was != null) was.web_watchers.remove(watcher);
            if (now != null) now.web_watchers.add(watcher);
            selection.clearSelection();
            reshaped();
        });
        showRoot.addListener((o, was, now) -> reshaped());
    }

    /** The rows after an item was opened or closed, or children came or went. A selected item that a closing hides gives its selection to what closed. */
    public void reshaped() {
        if (held) return;
        var top = root.get();
        var next = new ArrayList<TreeItem<T>>();
        if (top != null) {
            if (showRoot.get()) add(next, top);
            else for (var child : top.getChildren()) add(next, child);
        }
        var closed = new ArrayList<TreeItem<T>>();
        for (var item : selection.getSelectedItems()) {
            TreeItem<T> under = null;
            for (var up = item.getParent(); up != null; up = up.getParent()) if (!up.isExpanded() && (up != top || showRoot.get())) under = up;
            if (under != null) closed.add(under);
        }
        rows.setAll(next);
        selection.web_follow(null);
        update.run();
        selection.web_publish();
        for (var item : closed) if (rows.indexOf(item) >= 0) selection.select(rows.indexOf(item));
        mark.run();
    }

    private void add(List<TreeItem<T>> to, TreeItem<T> item) {
        to.add(item);
        if (item.isExpanded()) for (var child : item.getChildren()) add(to, child);
    }

    public int level(TreeItem<T> item) {
        var level = showRoot.get() ? 0 : -1;
        for (var up = item.getParent(); up != null; up = up.getParent()) level++;
        return Math.max(0, level);
    }

    /** Left closes or goes to the parent, Right opens or goes to the first child; false for any other key. */
    public boolean sideKey(DomEvent e) {
        var side = e.key().equals("ArrowLeft") ? -1 : e.key().equals("ArrowRight") ? 1 : 0;
        if (side == 0) return false;
        e.preventDefault();
        if (selection.web_focus < 0 || selection.web_focus >= rows.size()) return true;
        var at = rows.get(selection.web_focus);
        var open = !at.isLeaf() && at.isExpanded();
        if (side < 0 && open) at.setExpanded(false);
        else if (side < 0 && rows.indexOf(at.getParent()) >= 0) selection.clearAndSelect(rows.indexOf(at.getParent()));
        else if (side > 0 && open) selection.clearAndSelect(selection.web_focus + 1);
        else if (side > 0 && !at.isLeaf()) at.setExpanded(true);
        return true;
    }
}
