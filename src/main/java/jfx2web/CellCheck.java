package jfx2web;

import javafx.beans.property.Property;
import javafx.beans.value.ObservableValue;

/** The check box of the CheckBox cells: bound both ways to a Boolean property, enabled when table, column and cell are editable. */
final class CellCheck {
    private final CheckBox box = new CheckBox();
    private Property<Boolean> bound;

    @SuppressWarnings("unchecked")
    void show(ColumnCell<?, ?> cell, ObservableValue<?> value, boolean empty) {
        if (bound != null && (empty || bound != value)) {
            box.selectedProperty().unbindBidirectional(bound);
            bound = null;
        }
        if (empty) {
            cell.setGraphic(null);
            return;
        }
        if (!box.disableProperty().isBound()) box.disableProperty().bind(cell.view.editableProperty().and(cell.column.editableProperty()).and(cell.editableProperty()).not());
        cell.setGraphic(box);
        box.fragment();
        if (box.element() != null) CellDom.stopClicks(box.element());
        if (value instanceof Property<?> property) {
            if (bound == null) box.selectedProperty().bindBidirectional(bound = (Property<Boolean>) property);
        } else box.setSelected(value != null && Boolean.TRUE.equals(value.getValue()));
    }
}
