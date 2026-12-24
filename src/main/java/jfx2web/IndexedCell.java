package jfx2web;

import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import luvx.mutable.MutableElement_I;

/** A cell that is a row or part of one: it knows its index in the view's items, and carries JavaFX's row states in data-fx. */
public abstract class IndexedCell<T> extends Cell<T> {
    final ReadOnlyIntegerWrapper index = new ReadOnlyIntegerWrapper(this, "index", -1);
    final ReadOnlyBooleanWrapper rowFocused = new ReadOnlyBooleanWrapper(this, "focused");

    final <E extends MutableElement_I<?>> E states(E el) {
        el.addAttributes(Pseudo.of("filled", item.isNotNull()), Pseudo.of("odd", index.map(i -> i.intValue() % 2 == 1)),
            Pseudo.of("even", index.map(i -> i.intValue() % 2 == 0)), Pseudo.of("selected", selected), Pseudo.of("focused", rowFocused),
            Pseudo.of("editing", editing));
        return el;
    }

    public final ReadOnlyIntegerProperty indexProperty() { return index.getReadOnlyProperty(); }
    public final int getIndex() { return index.get(); }
}
