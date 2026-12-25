package jfx2web;

import javafx.scene.control.TableColumnBase;

import javafx.event.Event;
import javafx.event.EventType;

/** JavaFX's TableColumn.CellEditEvent, and TreeTableColumn's, whose row value is the TreeItem. */
public class CellEditEvent<R, T> extends Event {
    static final EventType<Event> EDIT = new EventType<>(Event.ANY, "LUVMLFX_CELL_EDIT");
    final transient TableColumnBase<R, T> column;
    final transient R rowValue;
    final int row;
    final transient T oldValue, newValue;

    CellEditEvent(TableColumnBase<R, T> column, R rowValue, int row, T oldValue, T newValue) {
        super(EDIT);
        this.column = column;
        this.rowValue = rowValue;
        this.row = row;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public TableColumnBase<R, T> getTableColumn() { return column; }
    public R getRowValue() { return rowValue; }
    public int getRow() { return row; }
    public T getOldValue() { return oldValue; }
    public T getNewValue() { return newValue; }
}
