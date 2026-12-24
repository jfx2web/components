package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/**
 * One row of a {@link ListView}. Override {@link #updateItem} as in JavaFX; it is called once, when the row is made for
 * its item. A click selects the row; a selected row has the style class "selected".
 */
public class ListCell<T> extends Labeled {
    final ObjectProperty<T> item = new SimpleObjectProperty<>(this, "item");
    final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(this, "selected");
    final ReadOnlyIntegerWrapper index = new ReadOnlyIntegerWrapper(this, "index", -1);
    ListView<T> listView;

    public ListCell() {
        super("");
        getStyleClass().add("list-cell");
        selected.addListener((o, was, now) -> {
            if (now) getStyleClass().add("selected");
            else getStyleClass().remove("selected");
        });
    }

    protected void updateItem(T item, boolean empty) {
        this.item.set(item);
        if (getClass() == ListCell.class) setText(empty || item == null ? "" : String.valueOf(item));
    }

    @Override
    protected MutableElement_I<?> render() {
        return li(Pseudo.of("filled", item.isNotNull()), Pseudo.of("odd", index.map(i -> i.intValue() % 2 == 1)), Pseudo.of("even", index.map(i -> i.intValue() % 2 == 0)),
            Pseudo.of("selected", selected), Pseudo.of("focused", selected), content(), onclick(() -> {
            if (listView == null) return;
            listView.getSelectionModel().select(getItem());
            listView.requestFocus();
        }));
    }

    public final ObjectProperty<T> itemProperty() { return item; }
    public final T getItem() { return item.get(); }
    public final ReadOnlyBooleanProperty selectedProperty() { return selected.getReadOnlyProperty(); }
    public final boolean isSelected() { return selected.get(); }
    public final ReadOnlyIntegerProperty indexProperty() { return index.getReadOnlyProperty(); }
    public final int getIndex() { return index.get(); }
    public final ListView<T> getListView() { return listView; }
}
