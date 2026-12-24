package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/**
 * One row of a {@link ListView}. Override {@link #updateItem} as in JavaFX. A click selects the row; a selected row has
 * the style class "selected".
 */
public class ListCell<T> extends IndexedCell<T> {
    ListView<T> listView;

    public ListCell() { getStyleClass().add("list-cell"); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (getClass() == ListCell.class) setText(empty || item == null ? "" : String.valueOf(item));
    }

    @Override
    protected MutableElement_I<?> render() {
        return states(li(content(), onclick(e -> {
            if (listView != null) RowInput.click(listView, listView.getSelectionModel(), getIndex(), e);
        })));
    }

    public final ListView<T> getListView() { return listView; }
}
