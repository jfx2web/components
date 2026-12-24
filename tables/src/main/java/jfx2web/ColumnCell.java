package jfx2web;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import luvml.DomEvent;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;

/** One cell of a row: what {@link TableCell} and {@link TreeTableCell} share. It follows the column's observable value of the row. */
public abstract class ColumnCell<R, T> extends IndexedCell<T> {
    TableColumnBase<R, T> column;
    ColumnView<R, ?> view;
    R rowItem;
    ObservableValue<T> observed;
    // a listener removed while it is being told is still told, so it looks who is talking
    private final ChangeListener<T> follow = (o, was, now) -> { if (o == observed) updateItem(now, false); };

    ColumnCell() { }

    /** Whether this is the class itself, which shows the value's text. */
    abstract boolean plain();

    /** What stands before the cell's content. */
    Frag_I<?> lead() { return frags(); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (plain()) setText(empty || item == null ? "" : String.valueOf(item));
    }

    @Override boolean keyboardEditable() { return !plain(); }

    /** Shows the column's value of this row's item, or nothing. */
    void show(R row, boolean none) {
        if (isEditing()) cancelEdit();
        if (observed != null) observed.removeListener(follow);
        rowItem = row;
        observed = none ? null : column.getCellObservableValue(row);
        if (observed == null) {
            updateItem(null, true);
            return;
        }
        observed.addListener(follow);
        updateItem(observed.getValue(), false);
    }

    @Override
    public void startEdit() {
        if (isEditing() || view == null || !view.isEditable() || !column.isEditable()) return;
        super.startEdit();
        if (!isEditing()) return;
        view.editing.started(this);
        tell(column.getOnEditStart(), null);
    }

    @Override
    public void cancelEdit() {
        if (!isEditing()) return;
        super.cancelEdit();
        tell(column.getOnEditCancel(), null);
    }

    @Override
    public void commitEdit(T value) {
        if (!isEditing()) return;
        var at = observed;
        var event = event(value);
        super.commitEdit(value);
        var handler = column.getOnEditCommit();
        if (handler != null) handler.handle(event);
        // the handler may have sorted the row away, and this cell then shows another one already
        if (observed == at) updateItem(at == null ? value : at.getValue(), false);
    }

    private CellEditEvent<R, T> event(T value) { return new CellEditEvent<>(column, rowItem, getIndex(), getItem(), value); }

    private void tell(EventHandler<CellEditEvent<R, T>> handler, T value) { if (handler != null) handler.handle(event(value)); }

    private void twice(DomEvent e) {
        startEdit();
        if (isEditing() && keyboardEditable()) e.stopPropagation();
    }

    MutableElement_I<?> cell() {
        var el = div(attr("role", "gridcell"), styleAttr("flex:0 0 auto;box-sizing:border-box;overflow:hidden;width:var(--fx-column-" + column.number + ")"),
            lead(), content(), ondblclick(this::twice));
        el.addAttributes(Bind.pseudoClass("filled", item.isNotNull()), Bind.pseudoClass("editing", editing));
        return el;
    }
}
