package javafx.scene.control.cell;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import jfx2web.CellCheck;

import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/**
 * A check box in a cell. With a BooleanProperty as the column's value, ticking writes it at once, as in JavaFX: no edit
 * events. The box is enabled when the table, the column and the cell are editable.
 */
public class CheckBoxTableCell<S, T> extends TableCell<S, T> {
    private final CellCheck check = new CellCheck();
    private final Callback<Integer, ObservableValue<Boolean>> state;

    public CheckBoxTableCell() { this(null); }

    public CheckBoxTableCell(Callback<Integer, ObservableValue<Boolean>> selectedState) {
        state = selectedState;
        getStyleClass().add("check-box-table-cell");
    }

    public static <S> Callback<TableColumn<S, Boolean>, TableCell<S, Boolean>> forTableColumn(TableColumn<S, Boolean> column) { return c -> new CheckBoxTableCell<>(); }

    public static <S> Callback<TableColumn<S, Boolean>, TableCell<S, Boolean>> forTableColumn(Callback<Integer, ObservableValue<Boolean>> selectedState) {
        return c -> new CheckBoxTableCell<>(selectedState);
    }

    @Override public boolean web_keyboardEditable() { return false; }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        check.show(this, empty ? null : state == null ? web_observed : state.call(getIndex()), empty);
    }
}
