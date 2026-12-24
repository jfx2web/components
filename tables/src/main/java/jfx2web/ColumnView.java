package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** What TableView and TreeTableView share: the columns and their header, sorting, widths, editing and the rows in sight. R is a row's item. */
public abstract class ColumnView<R, C extends TableColumnBase<R, ?>> extends Control {
    public static final Callback<ResizeFeatures, Boolean> UNCONSTRAINED_RESIZE_POLICY = ResizePolicies::unconstrained;
    public static final Callback<ResizeFeatures, Boolean> CONSTRAINED_RESIZE_POLICY = ResizePolicies::constrained;

    final ObservableList<C> columns = FXCollections.observableArrayList();
    final ObservableList<C> leaves = FXCollections.observableArrayList();
    final ObjectProperty<Node> placeholder = new SimpleObjectProperty<>(this, "placeholder");
    final DoubleProperty fixedCellSize = new SimpleDoubleProperty(this, "fixedCellSize", Region.USE_COMPUTED_SIZE);
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable");
    final ObjectProperty<Callback<ResizeFeatures, Boolean>> columnResizePolicy = new SimpleObjectProperty<>(this, "columnResizePolicy", UNCONSTRAINED_RESIZE_POLICY);
    final MultipleSelectionModel<R> selection = new MultipleSelectionModel<>(this::rowItems);
    final VirtualFlow<R, IndexedCell<?>> flow = new VirtualFlow<>(this::rowItems, this::ownRow, this::fill, this::mark, "div");
    final TableSorting<R, C> sorting = new TableSorting<>(this);
    private final Slot empty = new Slot("placeholder", styleAttr("flex:1;place-items:center")).display("grid");
    final List<ColumnHeader> headers = new ArrayList<>();
    final ColumnEditing<R> editing = new ColumnEditing<>(this);
    private JSObject root, track, body;
    private boolean fitted;

    ColumnView() {
        columns.addListener((ListChangeListener<C>) c -> columnsChanged());
        selection.changed = flow::mark;
        selection.reveal = flow::reveal;
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
        columnResizePolicy.addListener((o, was, now) -> {
            layoutColumns();
            edges();
        });
        var standard = new Label("No content in table");
        placeholder.addListener((o, was, now) -> empty.show(now == null ? standard : now));
        empty.show(standard);
    }

    abstract ObservableList<R> rowItems();
    abstract IndexedCell<?> newRow();

    private IndexedCell<?> ownRow() {
        var row = newRow();
        hold(row);
        return row;
    }

    @Override protected List<? extends Node> inside() { return flow.cells; }
    abstract void fill(IndexedCell<?> row, R item);
    abstract void applySort(Comparator<R> comparator);
    abstract String role();
    void marked(IndexedCell<?> row) { }
    void keys(DomEvent e) { RowInput.key(selection, rowItems().size(), flow.page(), e); }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected double usualHeight() { return getPrefHeight() == USE_COMPUTED_SIZE ? 400 : -1; }
    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        var el = div(attr("tabindex", "0"), attr("role", role()), styleAttr("flex-direction:column;min-width:0;min-height:0"),
            Bind.element("table", this::viewShown),
            div(class_("column-header-background"), styleAttr("overflow:hidden;flex:0 0 auto"),
                div(class_("header-track"), styleAttr("display:flex;width:max-content;min-width:100%"), Bind.element("headers", this::followHeaders),
                    div(class_("filler"), styleAttr("flex:1 0 0;box-sizing:border-box")))),
            div(class_("virtual-flow"), styleAttr("overflow:auto;flex:1 1 auto;min-height:0"), Bind.style("display", empty.managedProperty().map(m -> m ? "none" : null)),
                onscroll(() -> scrolled()), Bind.element("rows", this::followRows)),
            empty.fragment(),
            onkeydown(this::pressed));
        el.addAttributes(Bind.pseudoClass("constrained-resize", columnResizePolicy.map(p -> p != UNCONSTRAINED_RESIZE_POLICY)));
        return el;
    }

    private void pressed(DomEvent e) {
        if (isEditable() && (e.key().equals("Enter") || e.key().equals("F2")) && editing.start(selection.focus)) e.preventDefault();
        else keys(e);
    }

    private void viewShown(JSObject el) {
        root = el;
        widths();
    }

    private void followHeaders(JSObject el) {
        track = el;
        columnsChanged();
    }

    private void followRows(JSObject el) {
        body = el;
        flow.attach(el);
        RowDom.onResize(el, this::resized);
    }

    private void scrolled() {
        flow.scrolled();
        Dom.style(track, "transform", "translateX(" + -RowDom.scrollLeft(body) + "px)");
    }

    /** The width of the rows' viewport, 0 until shown. */
    double viewWidth() { return body == null ? 0 : ColumnDom.width(body); }

    private void resized() {
        if (viewWidth() <= 0) return;
        if (!fitted && !flow.cells.isEmpty()) {
            fitted = true;
            ColumnFit.fit(this);
        }
        layoutColumns();
    }

    void layoutColumns() { if (viewWidth() > 0) getColumnResizePolicy().call(new ResizeFeatures(this, null, 0)); }

    boolean resizeColumn(TableColumnBase<?, ?> column, double delta) { return getColumnResizePolicy().call(new ResizeFeatures(this, column, delta)); }

    void widths() {
        if (root != null) for (var column : columns) Dom.style(root, "--fx-column-" + column.number, column.getWidth() + "px");
    }

    void columnsChanged() {
        for (var column : columns) column.view = this;
        sorting.order.retainAll(columns);
        leaves.setAll(columns.stream().filter(TableColumnBase::isVisible).toList());
        widths();
        if (track != null) {
            headers.forEach(h -> Dom.remove(h.element()));
            headers.clear();
            for (var column : leaves) {
                var header = new ColumnHeader(this, column);
                headers.add(header);
                Dom.insert(track, Live.create(header), headers.size() - 1);
            }
            headers();
        }
        flow.rebuild();
        layoutColumns();
        edges();
    }

    /** The columns' edges go on below the last row. */
    private void edges() {
        if (flow.emptyRows != null) flow.emptyRows.columns(leaves.stream().map(c -> c.number).toList(), columnResizePolicy.get() != UNCONSTRAINED_RESIZE_POLICY);
    }

    void headers() {
        for (var header : headers) header.sorted(sorting.order.indexOf(header.column), sorting.order.size());
    }

    private void mark(IndexedCell<?> row) {
        row.selected.set(selection.isSelected(row.getIndex()));
        row.rowFocused.set(selection.focus == row.getIndex() && (row.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
        marked(row);
    }

    void emptied() { empty.setManaged(rowItems().isEmpty()); }

    /** Puts a column before the visible column now at this place: what dragging its header does. */
    void move(TableColumnBase<?, ?> column, int place) {
        var next = new ArrayList<>(columns);
        var at = next.indexOf(column);
        if (at < 0) return;
        var moved = next.remove(at);
        var others = leaves.stream().filter(c -> c != moved).toList();
        next.add(place < others.size() ? next.indexOf(others.get(place)) : next.size(), moved);
        if (!next.equals(columns)) columns.setAll(next);
    }

    /** Sorts again, for values that changed without the list saying so. */
    public void sort() { sorting.sort(); }
    public void scrollTo(int index) { flow.scrollTo(index); }
    public void refresh() { flow.refresh(); }

    public final ObservableList<C> getColumns() { return columns; }
    public final ObservableList<C> getVisibleLeafColumns() { return FXCollections.unmodifiableObservableList(leaves); }
    public final ObservableList<C> getSortOrder() { return sorting.order; }
    public final ReadOnlyObjectProperty<Comparator<R>> comparatorProperty() { return sorting.comparator.getReadOnlyProperty(); }
    public final Comparator<R> getComparator() { return sorting.comparator.get(); }
    public final MultipleSelectionModel<R> getSelectionModel() { return selection; }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean value) { editable.set(value); }
    public final ObjectProperty<Callback<ResizeFeatures, Boolean>> columnResizePolicyProperty() { return columnResizePolicy; }
    public final Callback<ResizeFeatures, Boolean> getColumnResizePolicy() { return columnResizePolicy.get(); }
    public final void setColumnResizePolicy(Callback<ResizeFeatures, Boolean> value) { columnResizePolicy.set(value); }
    public final ObjectProperty<Node> placeholderProperty() { return placeholder; }
    public final Node getPlaceholder() { return placeholder.get(); }
    public final void setPlaceholder(Node value) { placeholder.set(value); }
    public final DoubleProperty fixedCellSizeProperty() { return fixedCellSize; }
    public final double getFixedCellSize() { return fixedCellSize.get(); }
    public final void setFixedCellSize(double value) { fixedCellSize.set(value); }
}
