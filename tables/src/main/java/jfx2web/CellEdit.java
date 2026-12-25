package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.control.TableColumnBase;

/** What TableColumn's and TreeTableColumn's CellEditEvent share. */
public abstract class CellEdit<R, T> extends Event {
    private static final EventType<Event> EDIT = new EventType<>(Event.ANY, "TABLE_COLUMN_EDIT");
    public final transient TableColumnBase<R, T> web_column;
    public final int web_row;
    private final transient R rowValue;
    private final transient T oldValue, newValue;

    protected CellEdit(TableColumnBase<R, T> column, R rowValue, int row, T oldValue, T newValue) {
        super(EDIT);
        this.web_column = column;
        this.rowValue = rowValue;
        this.web_row = row;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public R getRowValue() { return rowValue; }
    public T getOldValue() { return oldValue; }
    public T getNewValue() { return newValue; }
}
