package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The header of one column: its text, the sort arrow and order dots, and the edge that resizes it. */
final class ColumnHeader extends Node {
    final TableView<?> table;
    final TableColumn<?, ?> column;
    private boolean resized;

    ColumnHeader(TableView<?> table, TableColumn<?, ?> column) {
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
            onclick(this::sort));
    }

    private void sort(DomEvent e) { table.sorting.click(column, (RowDom.modifiers((JSObject) e.raw()) & 1) != 0); }

    private void grab(DomEvent e) {
        if (!column.isResizable()) return;
        var width = column.getWidth();
        RowDom.dragAcross((JSObject) e.raw(), by -> column.resize(width + by));
        e.stopPropagation();
    }

    /** The arrow and the dots, from the column's place in the sort order. */
    void sorted(int place, int of) {
        if (element == null) return;
        Dom.word(element, "data-fx", "ascending", place >= 0 && column.getSortType() == SortType.ASCENDING);
        Dom.word(element, "data-fx", "descending", place >= 0 && column.getSortType() == SortType.DESCENDING);
        Dom.attr(element, "aria-sort", place < 0 ? null : column.getSortType() == SortType.ASCENDING ? "ascending" : "descending");
        Dom.attr(element, "data-sort-order", place < 0 || of < 2 ? null : String.valueOf(place + 1));
    }
}
