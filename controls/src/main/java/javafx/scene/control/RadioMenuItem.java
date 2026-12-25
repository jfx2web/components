package javafx.scene.control;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

/** A menu item of which at most one of its group is ticked; firing the ticked one leaves it so. */
public class RadioMenuItem extends MenuItem implements Toggle {
    public final BooleanProperty web_selected = new SimpleBooleanProperty(this, "selected", false);
    final ObjectProperty<ToggleGroup> toggleGroup = new SimpleObjectProperty<>(this, "toggleGroup");

    public RadioMenuItem() { this(""); }

    public RadioMenuItem(String text) {
        super(text);
        getStyleClass().add("radio-menu-item");
        web_selected.addListener((o, was, now) -> {
            var group = getToggleGroup();
            if (group == null) return;
            if (now) group.selectToggle(this);
            else if (group.getSelectedToggle() == this) group.selectToggle(null);
        });
        toggleGroup.addListener((o, was, now) -> {
            if (was != null) was.getToggles().remove(this);
            if (now != null && !now.getToggles().contains(this)) now.getToggles().add(this);
        });
    }

    @Override
    public void fire() {
        if (isDisable()) return;
        if (getToggleGroup() == null || !isSelected()) setSelected(!isSelected());
        super.fire();
    }

    @Override public final ObjectProperty<ToggleGroup> toggleGroupProperty() { return toggleGroup; }
    @Override public final ToggleGroup getToggleGroup() { return toggleGroup.get(); }
    @Override public final void setToggleGroup(ToggleGroup value) { toggleGroup.set(value); }
    @Override public final BooleanProperty selectedProperty() { return web_selected; }
    @Override public final boolean isSelected() { return web_selected.get(); }
    @Override public final void setSelected(boolean value) { web_selected.set(value); }
}
