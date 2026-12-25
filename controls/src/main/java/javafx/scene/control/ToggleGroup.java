package javafx.scene.control;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** The toggles of which at most one is selected. */
public class ToggleGroup {
    private static int made;
    /** The name the native radio buttons of this group share, so the arrow keys move among them. */
    final String name = "fx-toggle-group-" + ++made;
    final ObservableList<Toggle> toggles = FXCollections.observableArrayList();
    final ReadOnlyObjectWrapper<Toggle> selectedToggle = new ReadOnlyObjectWrapper<>(this, "selectedToggle");

    public ToggleGroup() {
        toggles.addListener((ListChangeListener<Toggle>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) if (!toggles.contains(gone)) leave(gone);
                for (var added : c.getAddedSubList()) join(added);
            }
        });
    }

    private void join(Toggle t) {
        if (t.getToggleGroup() != this) t.setToggleGroup(this);
        if (t.isSelected()) selectToggle(t);
    }

    private void leave(Toggle t) {
        if (selectedToggle.get() == t) selectedToggle.set(null);
        if (t.getToggleGroup() == this) t.setToggleGroup(null);
    }

    public final void selectToggle(Toggle toggle) {
        var was = selectedToggle.get();
        if (was == toggle) return;
        selectedToggle.set(toggle);
        if (was != null) was.setSelected(false);
        if (toggle != null) toggle.setSelected(true);
    }

    public final ObservableList<Toggle> getToggles() { return toggles; }
    public final ReadOnlyObjectProperty<Toggle> selectedToggleProperty() { return selectedToggle.getReadOnlyProperty(); }
    public final Toggle getSelectedToggle() { return selectedToggle.get(); }
}
