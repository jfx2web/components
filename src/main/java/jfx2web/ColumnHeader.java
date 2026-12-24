package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The header of one column: its text, the sort arrow and order dots, the edge that resizes it; dragged, it moves the column. */
final class ColumnHeader extends Node {
    final ColumnView<?, ?> table;
    final TableColumnBase<?, ?> column;

    ColumnHeader(ColumnView<?, ?> table, TableColumnBase<?, ?> column) {
        this.table = table;
        this.column = column;
        getStyleClass().add("column-header");
        getStyleClass().addAll(column.getStyleClass());
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(attr("role", "columnheader"),
            styleAttr("flex:0 0 auto;box-sizing:border-box;position:relative;width:var(--fx-column-" + column.number + ")"),
            span(class_("label"), Bind.text(column.text)),
            div(class_("sort-order-dots-container"), div(class_("sort-order-dot")), div(class_("sort-order-dot")), div(class_("sort-order-dot"))),
            div(class_("arrow")),
            span(class_("resize-handle"), styleAttr("position:absolute;top:0;bottom:0;right:0;width:6px;touch-action:none"),
                Bind.style("cursor", column.resizable.map(r -> r ? "col-resize" : null)), onpointerdown(this::grab), onclick(e -> e.stopPropagation())),
            onclick(this::sort), onpointerdown(this::drag));
    }

    private void sort(DomEvent e) {
        if (!ColumnDom.dragged(element())) table.sorting.click(column, (RowDom.modifiers((JSObject) e.raw()) & 1) != 0);
    }

    private void drag(DomEvent e) {
        if (column.isReorderable()) ColumnDom.dragColumn((JSObject) e.raw(), element(), place -> table.move(column, (int) place));
    }

    private void grab(DomEvent e) {
        if (!column.isResizable()) return;
        var width = column.getWidth();
        RowDom.dragAcross((JSObject) e.raw(), by -> table.resizeColumn(column, width + by - column.getWidth()));
        e.stopPropagation();
    }

    /** The arrow and the dots, from the column's place in the sort order. */
    void sorted(int place, int of) {
        if (element() == null) return;
        Dom.word(element(), "data-fx", "ascending", place >= 0 && column.getSortType() == SortType.ASCENDING);
        Dom.word(element(), "data-fx", "descending", place >= 0 && column.getSortType() == SortType.DESCENDING);
        Dom.attr(element(), "aria-sort", place < 0 ? null : column.getSortType() == SortType.ASCENDING ? "ascending" : "descending");
        Dom.attr(element(), "data-sort-order", place < 0 || of < 2 ? null : String.valueOf(place + 1));
    }
}
