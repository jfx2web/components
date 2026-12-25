package javafx.scene.control;

import jfx2web.Bind;

import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import luvx.mutable.MutableElement_I;

/** A cell that is a row or part of one: it knows its index in the view's items, and carries JavaFX's row states in data-fx. */
public abstract class IndexedCell<T> extends Cell<T> {
    public final ReadOnlyIntegerWrapper web_index = new ReadOnlyIntegerWrapper(this, "index", -1);
    public final ReadOnlyBooleanWrapper web_rowFocused = new ReadOnlyBooleanWrapper(this, "focused");

    final <E extends MutableElement_I<?>> E web_states(E el) {
        el.addAttributes(Bind.pseudoClass("filled", web_item.isNotNull()), Bind.pseudoClass("odd", web_index.map(i -> i.intValue() % 2 == 1)),
            Bind.pseudoClass("even", web_index.map(i -> i.intValue() % 2 == 0)), Bind.pseudoClass("selected", web_selected), Bind.pseudoClass("focused", web_rowFocused),
            Bind.pseudoClass("editing", web_editing));
        return el;
    }

    public final ReadOnlyIntegerProperty indexProperty() { return web_index.getReadOnlyProperty(); }
    public final int getIndex() { return web_index.get(); }
}
