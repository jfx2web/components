package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import luvsfx.modena.TableViewCss;

/**
 * A table: a row per item, a {@link TableColumn} per value shown. Headers sort by a click and resize by their edge. For a
 * sorted view of a list, give it a SortedList and bind the list's comparatorProperty to the table's. Only the rows in
 * sight are in the page. Keys and selection as in {@link ListView}; rows are selected, not single cells.
 */
public class TableView<S> extends Control {
    final ObjectProperty<ObservableList<S>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObservableList<TableColumn<S, ?>> columns = FXCollections.observableArrayList();
    final ObjectProperty<Callback<TableView<S>, TableRow<S>>> rowFactory = new SimpleObjectProperty<>(this, "rowFactory");
    final ObjectProperty<Node> placeholder = new SimpleObjectProperty<>(this, "placeholder");
    final DoubleProperty fixedCellSize = new SimpleDoubleProperty(this, "fixedCellSize", Region.USE_COMPUTED_SIZE);
    final MultipleSelectionModel<S> selection = new MultipleSelectionModel<>(items::get);
    final VirtualFlow<S, TableRow<S>> flow = new VirtualFlow<>(items::get, this::newRow, (row, item) -> row.updateItem(item, false), this::mark, "div");
    final TableSorting<S> sorting = new TableSorting<>(this);
    final ListChangeListener<S> follower = this::itemsChanged;
    private final Slot empty = new Slot("placeholder", styleAttr("flex:1;place-items:center")).display("grid");
    private final List<ColumnHeader> headers = new ArrayList<>();
    private JSObject root, track;

    public TableView() { this(FXCollections.observableArrayList()); }

    public TableView(ObservableList<S> items) {
        this.items.set(items);
        getStyleClass().add("table-view");
        Theme.needs("table-view", TableViewCss::rules);
        items.addListener(follower);
        this.items.addListener((o, was, now) -> {
            if (was != null) was.removeListener(follower);
            now.addListener(follower);
            selection.clearSelection();
            sorting.apply();
            flow.rebuild();
            emptied();
        });
        columns.addListener((ListChangeListener<TableColumn<S, ?>>) c -> columnsChanged());
        selection.changed = flow::mark;
        selection.reveal = flow::reveal;
        rowFactory.addListener((o, was, now) -> flow.rebuild());
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
        var standard = new Label("No content in table");
        placeholder.addListener((o, was, now) -> empty.show(now == null ? standard : now));
        empty.show(standard);
        emptied();
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        return div(attr("tabindex", "0"), attr("role", "grid"), styleAttr("flex-direction:column;min-width:0;min-height:0"),
            new OnAttach("table", this::tableShown),
            div(class_("column-header-background"), styleAttr("overflow:hidden;flex:0 0 auto"),
                div(class_("header-track"), styleAttr("display:flex;width:max-content;min-width:100%"), new OnAttach("headers", this::followHeaders),
                    div(class_("filler"), styleAttr("flex:1 0 0;box-sizing:border-box")))),
            div(class_("virtual-flow"), styleAttr("overflow:auto;flex:1 1 auto;min-height:0"), Bind.style("display", empty.managed.map(m -> m ? "none" : null)),
                onscroll(() -> scrolled()), new OnAttach("rows", el -> { body = el; flow.attach(el); })),
            empty.fragment(),
            onkeydown(e -> RowInput.key(selection, getItems().size(), flow.page(), e)));
    }

    private JSObject body;

    private void scrolled() {
        flow.scrolled();
        Dom.style(track, "transform", "translateX(" + -RowDom.scrollLeft(body) + "px)");
    }

    private void tableShown(JSObject el) {
        root = el;
        widths();
    }

    private void followHeaders(JSObject el) {
        track = el;
        columnsChanged();
    }

    void widths() {
        if (root != null) for (var column : columns) Dom.style(root, "--fx-column-" + column.number, column.getWidth() + "px");
    }

    private void columnsChanged() {
        for (var column : columns) column.tableView = this;
        sorting.order.retainAll(columns);
        widths();
        if (track != null) {
            headers.forEach(h -> Dom.remove(h.element));
            headers.clear();
            for (var column : columns) {
                var header = new ColumnHeader(this, column);
                headers.add(header);
                Dom.insert(track, Live.create(header), headers.size() - 1);
            }
            headers();
        }
        flow.rebuild();
    }

    void headers() {
        for (var header : headers) header.sorted(sorting.order.indexOf(header.column), sorting.order.size());
    }

    private TableRow<S> newRow() {
        var factory = rowFactory.get();
        var row = factory == null ? new TableRow<S>() : factory.call(this);
        row.columns(this);
        row.owner = this;
        return row;
    }

    @Override List<? extends Node> inside() { return flow.cells; }

    private void mark(TableRow<S> row) {
        row.selected.set(selection.isSelected(row.getIndex()));
        row.rowFocused.set(selection.focus == row.getIndex() && (row.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
    }

    private void emptied() { empty.setManaged(getItems().isEmpty()); }

    private void itemsChanged(ListChangeListener.Change<? extends S> c) {
        selection.follow(c);
        c.reset();
        flow.changed(c);
        selection.publish();
        emptied();
    }

    /** Sorts again, for values that changed without the list saying so. */
    public void sort() { sorting.sort(); }
    public void scrollTo(int index) { flow.scrollTo(index); }
    public void refresh() { flow.refresh(); }

    public final ObservableList<TableColumn<S, ?>> getColumns() { return columns; }
    public final ObservableList<TableColumn<S, ?>> getSortOrder() { return sorting.order; }
    public final ReadOnlyObjectProperty<Comparator<S>> comparatorProperty() { return sorting.comparator.getReadOnlyProperty(); }
    public final Comparator<S> getComparator() { return sorting.comparator.get(); }
    public final MultipleSelectionModel<S> getSelectionModel() { return selection; }
    public final ObjectProperty<ObservableList<S>> itemsProperty() { return items; }
    public final ObservableList<S> getItems() { return items.get(); }
    public final void setItems(ObservableList<S> value) { items.set(value); }
    public final ObjectProperty<Callback<TableView<S>, TableRow<S>>> rowFactoryProperty() { return rowFactory; }
    public final Callback<TableView<S>, TableRow<S>> getRowFactory() { return rowFactory.get(); }
    public final void setRowFactory(Callback<TableView<S>, TableRow<S>> value) { rowFactory.set(value); }
    public final ObjectProperty<Node> placeholderProperty() { return placeholder; }
    public final Node getPlaceholder() { return placeholder.get(); }
    public final void setPlaceholder(Node value) { placeholder.set(value); }
    public final DoubleProperty fixedCellSizeProperty() { return fixedCellSize; }
    public final double getFixedCellSize() { return fixedCellSize.get(); }
    public final void setFixedCellSize(double value) { fixedCellSize.set(value); }
}
