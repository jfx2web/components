package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvx.mutable.MutableElement_I;
import luvsfx.modena.ListViewCss;

/**
 * A list of items, shown by {@link ListCell}s made by the cell factory. The rows follow the items list: an added, removed
 * or moved item adds, removes or moves only its row. A FilteredList or SortedList works as the items. Only the rows in
 * sight are in the page. A click selects a row; with the list focused, arrows, Home, End, PageUp and PageDown move the selection.
 */
public class ListView<T> extends Control {
    final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final DoubleProperty fixedCellSize = new SimpleDoubleProperty(this, "fixedCellSize", Region.USE_COMPUTED_SIZE);
    final MultipleSelectionModel<T> selection = new MultipleSelectionModel<>(items::get);
    final VirtualFlow<T, ListCell<T>> flow = new VirtualFlow<>(items::get, this::newCell, (cell, item) -> cell.updateItem(item, false), this::mark, "li");
    final ListChangeListener<T> follower = this::itemsChanged;

    public ListView() { this(FXCollections.observableArrayList()); }

    public ListView(ObservableList<T> items) {
        this.items.set(items);
        getStyleClass().add("list-view");
        Theme.needs("list-view", ListViewCss::rules);
        items.addListener(follower);
        this.items.addListener((o, was, now) -> {
            if (was != null) was.removeListener(follower);
            now.addListener(follower);
            selection.clearSelection();
            flow.rebuild();
        });
        selection.changed = flow::mark;
        selection.reveal = flow::reveal;
        cellFactory.addListener((o, was, now) -> flow.rebuild());
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> render() {
        return ul(attr("tabindex", "0"), styleAttr("overflow:auto"), onkeydown(e -> RowInput.key(selection, getItems().size(), flow.page(), e)),
            onscroll(() -> flow.scrolled()), new OnAttach("items", flow::attach));
    }

    private ListCell<T> newCell() {
        var factory = cellFactory.get();
        var cell = factory == null ? new ListCell<T>() : factory.call(this);
        cell.listView = this;
        cell.owner = this;
        return cell;
    }

    @Override List<? extends Node> inside() { return flow.cells; }

    private void mark(ListCell<T> cell) {
        cell.selected.set(selection.isSelected(cell.getIndex()));
        cell.rowFocused.set(selection.focus == cell.getIndex() && (cell.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
    }

    private void itemsChanged(ListChangeListener.Change<? extends T> c) {
        selection.follow(c);
        c.reset();
        flow.changed(c);
        selection.publish();
    }

    /** Scrolls the list so that this row is in sight. */
    public void scrollTo(int index) { flow.scrollTo(index); }

    /** Fills the rows again, for changes the list does not report. */
    public void refresh() { flow.refresh(); }

    public final MultipleSelectionModel<T> getSelectionModel() { return selection; }
    public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
    public final ObservableList<T> getItems() { return items.get(); }
    public final void setItems(ObservableList<T> value) { items.set(value); }
    public final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<ListView<T>, ListCell<T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) { cellFactory.set(value); }
    public final DoubleProperty fixedCellSizeProperty() { return fixedCellSize; }
    public final double getFixedCellSize() { return fixedCellSize.get(); }
    public final void setFixedCellSize(double value) { fixedCellSize.set(value); }
}
