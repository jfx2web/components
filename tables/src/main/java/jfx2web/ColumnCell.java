package jfx2web;

import javafx.scene.control.IndexedCell;
import javafx.scene.control.TableColumnBase;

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
    public TableColumnBase<R, T> web_column;
    public ColumnView<R, ?> web_view;
    R rowItem;
    public ObservableValue<T> web_observed;
    // a listener removed while it is being told is still told, so it looks who is talking
    private final ChangeListener<T> follow = (o, was, now) -> { if (o == web_observed) updateItem(now, false); };

    public ColumnCell() { }

    /** Whether this is the class itself, which shows the value's text. */
    public abstract boolean web_plain();

    /** What stands before the cell's content. */
    public Frag_I<?> web_lead() { return frags(); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (web_plain()) setText(empty || item == null ? "" : String.valueOf(item));
    }

    @Override public boolean web_keyboardEditable() { return !web_plain(); }

    /** Shows the column's value of this row's item, or nothing. */
    public void web_show(R row, boolean none) {
        if (isEditing()) cancelEdit();
        if (web_observed != null) web_observed.removeListener(follow);
        rowItem = row;
        web_observed = none ? null : web_column.getCellObservableValue(row);
        if (web_observed == null) {
            updateItem(null, true);
            return;
        }
        web_observed.addListener(follow);
        updateItem(web_observed.getValue(), false);
    }

    @Override
    public void startEdit() {
        if (isEditing() || web_view == null || !web_view.isEditable() || !web_column.isEditable()) return;
        super.startEdit();
        if (!isEditing()) return;
        web_view.web_editing.started(this);
        tell(web_column.getOnEditStart(), null);
    }

    @Override
    public void cancelEdit() {
        if (!isEditing()) return;
        super.cancelEdit();
        tell(web_column.getOnEditCancel(), null);
    }

    @Override
    public void commitEdit(T value) {
        if (!isEditing()) return;
        var at = web_observed;
        var event = event(value);
        super.commitEdit(value);
        var handler = web_column.getOnEditCommit();
        if (handler != null) handler.handle(event);
        // the handler may have sorted the row away, and this cell then shows another one already
        if (web_observed == at) updateItem(at == null ? value : at.getValue(), false);
    }

    private CellEditEvent<R, T> event(T value) { return new CellEditEvent<>(web_column, rowItem, getIndex(), getItem(), value); }

    private void tell(EventHandler<CellEditEvent<R, T>> handler, T value) { if (handler != null) handler.handle(event(value)); }

    private void twice(DomEvent e) {
        startEdit();
        if (isEditing() && web_keyboardEditable()) e.stopPropagation();
    }

    public MutableElement_I<?> web_cell() {
        var el = div(attr("role", "gridcell"), styleAttr("flex:0 0 auto;box-sizing:border-box;overflow:hidden;width:var(--fx-column-" + web_column.web_number + ")"),
            web_lead(), web_content(), ondblclick(this::twice));
        el.addAttributes(Bind.pseudoClass("filled", web_item.isNotNull()), Bind.pseudoClass("editing", web_editing));
        return el;
    }
}
