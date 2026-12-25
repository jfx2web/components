package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.RowInput;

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
        if (getClass() != ListCell.class) return;
        var node = !empty && item instanceof Node n ? n : null;
        setText(empty || item == null || node != null ? "" : String.valueOf(item));
        if (getGraphic() != node) setGraphic(node);
    }

    @Override
    public void startEdit() {
        if (isEditing() || listView == null || !listView.isEditable()) return;
        super.startEdit();
        if (isEditing()) listView.web_editing(this);
    }

    @Override
    public void cancelEdit() {
        if (!isEditing()) return;
        super.cancelEdit();
        listView.web_cancelled(getIndex());
    }

    @Override
    public void commitEdit(T value) {
        if (!isEditing()) return;
        var at = getIndex();
        var was = getItem();
        super.commitEdit(value);
        listView.web_committed(at, value);
        // a handler that left the list as it was: show what the list holds
        if (getIndex() == at && getItem() == was) updateItem(listView.getItems().get(at), false);
    }

    @Override public boolean web_keyboardEditable() { return getClass() != ListCell.class; }

    @Override
    protected MutableElement_I<?> web_render() {
        return web_states(li(web_content(), onclick(e -> {
            if (listView != null) RowInput.click(listView, listView.getSelectionModel(), getIndex(), e);
        }), ondblclick(() -> startEdit())));
    }

    public final ListView<T> getListView() { return listView; }
}
