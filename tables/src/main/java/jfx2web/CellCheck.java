package jfx2web;

import javafx.scene.control.CheckBox;

import javafx.beans.property.Property;
import javafx.beans.value.ObservableValue;

/** The check box of the CheckBox cells: bound both ways to a Boolean property, enabled when table, column and cell are editable. */
public final class CellCheck {
    private final CheckBox box = new CheckBox();
    private Property<Boolean> bound;

    @SuppressWarnings("unchecked")
    public void show(ColumnCell<?, ?> cell, ObservableValue<?> value, boolean empty) {
        if (bound != null && (empty || bound != value)) {
            box.selectedProperty().unbindBidirectional(bound);
            bound = null;
        }
        if (empty) {
            cell.setGraphic(null);
            return;
        }
        if (!box.disableProperty().isBound()) box.disableProperty().bind(cell.web_view.editableProperty().and(cell.web_column.editableProperty()).and(cell.editableProperty()).not());
        cell.setGraphic(box);
        box.web_fragment();
        if (box.web_element() != null) CellDom.stopClicks(box.web_element());
        if (value instanceof Property<?> property) {
            if (bound == null) box.selectedProperty().bindBidirectional(bound = (Property<Boolean>) property);
        } else box.setSelected(value != null && Boolean.TRUE.equals(value.getValue()));
    }
}
