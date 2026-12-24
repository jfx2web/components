package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import luvx.mutable.MutableElement_I;

/** One cell of a table row. Override {@link #updateItem} as in JavaFX; it follows the column's observable value of the row. */
public class TableCell<S, T> extends IndexedCell<T> {
    TableColumn<S, T> tableColumn;
    TableRow<S> tableRow;
    private ObservableValue<T> observed;
    // a listener removed while it is being told is still told, so it looks who is talking
    private final ChangeListener<T> follow = (o, was, now) -> { if (o == observed) updateItem(now, false); };

    public TableCell() { getStyleClass().add("table-cell"); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (getClass() == TableCell.class) setText(empty || item == null ? "" : String.valueOf(item));
    }

    /** Shows the column's value of this row's item, or nothing. */
    void show(S rowItem, boolean none) {
        if (observed != null) observed.removeListener(follow);
        observed = none ? null : tableColumn.getCellObservableValue(rowItem);
        if (observed == null) {
            updateItem(null, true);
            return;
        }
        observed.addListener(follow);
        updateItem(observed.getValue(), false);
    }

    @Override
    protected MutableElement_I<?> render() {
        var el = div(attr("role", "gridcell"), styleAttr("flex:0 0 auto;box-sizing:border-box;overflow:hidden;width:var(--fx-column-" + tableColumn.number + ")"), content());
        el.addAttributes(Pseudo.of("filled", item.isNotNull()));
        return el;
    }

    public final TableColumn<S, T> getTableColumn() { return tableColumn; }
    public final TableRow<S> getTableRow() { return tableRow; }
    public final TableView<S> getTableView() { return tableColumn.tableView; }
}
