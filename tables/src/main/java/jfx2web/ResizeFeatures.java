package jfx2web;

import javafx.scene.control.TableColumnBase;

/** What a column resize policy is given: a column dragged by {@code delta}, or no column when the view is laid out. */
public final class ResizeFeatures {
    final ColumnView<?, ?> table;
    final TableColumnBase<?, ?> column;
    final double delta;

    ResizeFeatures(ColumnView<?, ?> table, TableColumnBase<?, ?> column, double delta) {
        this.table = table;
        this.column = column;
        this.delta = delta;
    }

    public ColumnView<?, ?> getTable() { return table; }
    public TableColumnBase<?, ?> getColumn() { return column; }
    public double getDelta() { return delta; }
}
