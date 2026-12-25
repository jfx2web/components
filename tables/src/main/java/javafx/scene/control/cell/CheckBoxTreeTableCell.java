package javafx.scene.control.cell;

import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import jfx2web.CellCheck;

import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/**
 * A check box in a cell. With a BooleanProperty as the column's value, ticking writes it at once, as in JavaFX: no edit
 * events. The box is enabled when the table, the column and the cell are editable.
 */
public class CheckBoxTreeTableCell<S, T> extends TreeTableCell<S, T> {
    private final CellCheck check = new CellCheck();
    private final Callback<Integer, ObservableValue<Boolean>> state;

    public CheckBoxTreeTableCell() { this(null); }

    public CheckBoxTreeTableCell(Callback<Integer, ObservableValue<Boolean>> selectedState) {
        state = selectedState;
        getStyleClass().add("check-box-tree-table-cell");
    }

    public static <S> Callback<TreeTableColumn<S, Boolean>, TreeTableCell<S, Boolean>> forTreeTableColumn(TreeTableColumn<S, Boolean> column) { return c -> new CheckBoxTreeTableCell<>(); }

    public static <S> Callback<TreeTableColumn<S, Boolean>, TreeTableCell<S, Boolean>> forTreeTableColumn(Callback<Integer, ObservableValue<Boolean>> selectedState) {
        return c -> new CheckBoxTreeTableCell<>(selectedState);
    }

    @Override public boolean web_keyboardEditable() { return false; }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        check.show(this, empty ? null : state == null ? web_observed : state.call(getIndex()), empty);
    }
}
