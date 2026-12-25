package javafx.scene.control;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/** A menu item with a tick: firing it turns it on and off. */
public class CheckMenuItem extends MenuItem {
    public final BooleanProperty web_selected = new SimpleBooleanProperty(this, "selected", false);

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

    public final BooleanProperty selectedProperty() { return web_selected; }
    public final boolean isSelected() { return web_selected.get(); }
    public final void setSelected(boolean value) { web_selected.set(value); }
}
