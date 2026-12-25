package javafx.scene.control;

import jfx2web.DialogParts;

import java.util.Arrays;
import java.util.Collection;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyObjectProperty;

/** Asks for one of a few: the result is the chosen item, or nothing if cancelled. */
public class ChoiceDialog<T> extends Dialog<T> {
    private final ComboBox<T> combo = new ComboBox<>();
    private final T defaultChoice;

    public ChoiceDialog() { this(null, java.util.List.<T>of()); }

    @SafeVarargs
    public ChoiceDialog(T defaultChoice, T... choices) { this(defaultChoice, Arrays.asList(choices)); }

    public ChoiceDialog(T defaultChoice, Collection<T> choices) {
        this.defaultChoice = defaultChoice;
        combo.getItems().addAll(choices);
        if (defaultChoice != null) combo.setValue(defaultChoice);
        DialogParts.ask(this, "choice-dialog", combo);
        setResultConverter(type -> type.getButtonData() == ButtonBar.ButtonData.OK_DONE ? combo.getValue() : null);
    }

    public final ObservableList<T> getItems() { return combo.getItems(); }
    public final T getSelectedItem() { return combo.getValue(); }
    public final void setSelectedItem(T item) { combo.setValue(item); }
    public final ReadOnlyObjectProperty<T> selectedItemProperty() { return combo.getSelectionModel().selectedItemProperty(); }
    public final T getDefaultChoice() { return defaultChoice; }
}
