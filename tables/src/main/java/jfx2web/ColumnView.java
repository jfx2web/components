package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.Label;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumnBase;
import javafx.scene.layout.Region;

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
    public final MultipleSelectionModel<R> web_selection = new MultipleSelectionModel<>(this::web_rowItems);
    public final VirtualFlow<R, IndexedCell<?>> web_flow = new VirtualFlow<>(this::web_rowItems, this::ownRow, this::web_fill, this::mark, "div");
    public final TableSorting<R, C> web_sorting = new TableSorting<>(this);
    private final Slot empty = new Slot("placeholder", styleAttr("flex:1;place-items:center")).display("grid");
    final List<ColumnHeader> headers = new ArrayList<>();
    public final ColumnEditing<R> web_editing = new ColumnEditing<>(this);
    private JSObject root, track, body;
    private boolean fitted;

    public ColumnView() {
        columns.addListener((ListChangeListener<C>) c -> web_columnsChanged());
        web_selection.web_changed = web_flow::mark;
        web_selection.web_reveal = web_flow::reveal;
        fixedCellSize.addListener((o, was, now) -> web_flow.fixedCellSize(now.doubleValue()));
        columnResizePolicy.addListener((o, was, now) -> {
            web_layoutColumns();
            edges();
        });
        var standard = new Label("No content in table");
        placeholder.addListener((o, was, now) -> empty.show(now == null ? standard : now));
        empty.show(standard);
    }

    public abstract ObservableList<R> web_rowItems();
    public abstract IndexedCell<?> web_newRow();

    private IndexedCell<?> ownRow() {
        var row = web_newRow();
        web_hold(row);
        return row;
    }

    @Override public List<? extends Node> web_inside() { return web_flow.cells; }
    public abstract void web_fill(IndexedCell<?> row, R item);
    public abstract void web_applySort(Comparator<R> comparator);
    public abstract String web_role();
    public void web_marked(IndexedCell<?> row) { }
    public void web_keys(DomEvent e) { RowInput.key(web_selection, web_rowItems().size(), web_flow.page(), e); }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override public double web_usualHeight() { return getPrefHeight() == USE_COMPUTED_SIZE ? 400 : -1; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        var el = div(attr("tabindex", "0"), attr("role", web_role()), styleAttr("flex-direction:column;min-width:0;min-height:0"),
            Bind.element("table", this::viewShown),
            div(class_("column-header-background"), styleAttr("overflow:hidden;flex:0 0 auto"),
                div(class_("header-track"), styleAttr("display:flex;width:max-content;min-width:100%"), Bind.element("headers", this::followHeaders),
                    div(class_("filler"), styleAttr("flex:1 0 0;box-sizing:border-box")))),
            div(class_("virtual-flow"), styleAttr("overflow:auto;flex:1 1 auto;min-height:0"), Bind.style("display", empty.managedProperty().map(m -> m ? "none" : null)),
                onscroll(() -> scrolled()), Bind.element("rows", this::followRows)),
            empty.web_fragment(),
            onkeydown(this::pressed));
        el.addAttributes(Bind.pseudoClass("constrained-resize", columnResizePolicy.map(p -> p != UNCONSTRAINED_RESIZE_POLICY)));
        return el;
    }

    private void pressed(DomEvent e) {
        if (isEditable() && (e.key().equals("Enter") || e.key().equals("F2")) && web_editing.start(web_selection.web_focus)) e.preventDefault();
        else web_keys(e);
    }

    private void viewShown(JSObject el) {
        root = el;
        web_widths();
    }

    private void followHeaders(JSObject el) {
        track = el;
        web_columnsChanged();
    }

    private void followRows(JSObject el) {
        body = el;
        web_flow.attach(el);
        RowDom.onResize(el, this::resized);
    }

    private void scrolled() {
        web_flow.scrolled();
        Dom.style(track, "transform", "translateX(" + -RowDom.scrollLeft(body) + "px)");
    }

    /** The width of the rows' viewport, 0 until shown. */
    double web_viewWidth() { return body == null ? 0 : ColumnDom.width(body); }

    private void resized() {
        if (web_viewWidth() <= 0) return;
        if (!fitted && !web_flow.cells.isEmpty()) {
            fitted = true;
            ColumnFit.fit(this);
        }
        web_layoutColumns();
    }

    void web_layoutColumns() { if (web_viewWidth() > 0) getColumnResizePolicy().call(new ResizeFeatures(this, null, 0)); }

    boolean resizeColumn(TableColumnBase<?, ?> column, double delta) { return getColumnResizePolicy().call(new ResizeFeatures(this, column, delta)); }

    public void web_widths() {
        if (root != null) for (var column : columns) Dom.style(root, "--fx-column-" + column.web_number, column.getWidth() + "px");
    }

    public void web_columnsChanged() {
        for (var column : columns) column.web_view = this;
        web_sorting.order.retainAll(columns);
        leaves.setAll(columns.stream().filter(TableColumnBase::isVisible).toList());
        web_widths();
        if (track != null) {
            headers.forEach(h -> Dom.remove(h.web_element()));
            headers.clear();
            for (var column : leaves) {
                var header = new ColumnHeader(this, column);
                headers.add(header);
                Dom.insert(track, Live.create(header), headers.size() - 1);
            }
            web_headers();
        }
        web_flow.rebuild();
        web_layoutColumns();
        edges();
    }

    /** The columns' edges go on below the last row. */
    private void edges() {
        if (web_flow.emptyRows != null) web_flow.emptyRows.columns(leaves.stream().map(c -> c.web_number).toList(), columnResizePolicy.get() != UNCONSTRAINED_RESIZE_POLICY);
    }

    void web_headers() {
        for (var header : headers) header.sorted(web_sorting.order.indexOf(header.column), web_sorting.order.size());
    }

    private void mark(IndexedCell<?> row) {
        row.web_selected.set(web_selection.isSelected(row.getIndex()));
        row.web_rowFocused.set(web_selection.web_focus == row.getIndex() && (row.isSelected() || web_selection.getSelectionMode() == SelectionMode.MULTIPLE));
        web_marked(row);
    }

    public void web_emptied() { empty.setManaged(web_rowItems().isEmpty()); }

    /** Puts a column before the visible column now at this place: what dragging its header does. */
    void web_move(TableColumnBase<?, ?> column, int place) {
        var next = new ArrayList<>(columns);
        var at = next.indexOf(column);
        if (at < 0) return;
        var moved = next.remove(at);
        var others = leaves.stream().filter(c -> c != moved).toList();
        next.add(place < others.size() ? next.indexOf(others.get(place)) : next.size(), moved);
        if (!next.equals(columns)) columns.setAll(next);
    }

    /** Sorts again, for values that changed without the list saying so. */
    public void sort() { web_sorting.sort(); }
    public void scrollTo(int index) { web_flow.scrollTo(index); }
    public void refresh() { web_flow.refresh(); }

    public final ObservableList<C> getColumns() { return columns; }
    public final ObservableList<C> getVisibleLeafColumns() { return FXCollections.unmodifiableObservableList(leaves); }
    public final ObservableList<C> getSortOrder() { return web_sorting.order; }
    public final ReadOnlyObjectProperty<Comparator<R>> comparatorProperty() { return web_sorting.comparator.getReadOnlyProperty(); }
    public final Comparator<R> getComparator() { return web_sorting.comparator.get(); }
    public final MultipleSelectionModel<R> getSelectionModel() { return web_selection; }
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
