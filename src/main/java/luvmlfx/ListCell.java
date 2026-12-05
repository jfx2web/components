package luvmlfx;

import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** One row of a {@link ListView}. Override {@link #updateItem} as in JavaFX; it is called once, when the row is made for its item. */
public class ListCell<T> extends Labeled {
    final ObjectProperty<T> item = new SimpleObjectProperty<>(this, "item");

    public ListCell() {
        super("");
        getStyleClass().add("list-cell");
    }

    protected void updateItem(T item, boolean empty) {
        this.item.set(item);
        if (getClass() == ListCell.class) setText(empty || item == null ? "" : String.valueOf(item));
    }

    @Override
    protected MutableElement_I<?> render() { return li(content()); }

    public final ObjectProperty<T> itemProperty() { return item; }
    public final T getItem() { return item.get(); }
}
