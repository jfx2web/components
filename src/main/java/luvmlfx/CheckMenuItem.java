package luvmlfx;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/** A menu item with a tick: firing it turns it on and off. */
public class CheckMenuItem extends MenuItem {
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected", false);

    public CheckMenuItem() { this(""); }

    public CheckMenuItem(String text) {
        super(text);
        getStyleClass().add("check-menu-item");
    }

    @Override
    public void fire() {
        if (isDisable()) return;
        setSelected(!isSelected());
        super.fire();
    }

    public final BooleanProperty selectedProperty() { return selected; }
    public final boolean isSelected() { return selected.get(); }
    public final void setSelected(boolean value) { selected.set(value); }
}
