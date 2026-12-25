package javafx.scene.control;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Node;

/** A menu item that shows a node of the app's: a slider in a menu, a search field. */
public class CustomMenuItem extends MenuItem {
    public final ObjectProperty<Node> web_content = new SimpleObjectProperty<>(this, "content");
    public final BooleanProperty web_hideOnClick = new SimpleBooleanProperty(this, "hideOnClick", true);

    public CustomMenuItem() { this(null, true); }
    public CustomMenuItem(Node node) { this(node, true); }
    public CustomMenuItem(Node node, boolean hideOnClick) {
        getStyleClass().add("custom-menu-item");
        setContent(node);
        setHideOnClick(hideOnClick);
    }

    public final ObjectProperty<Node> contentProperty() { return web_content; }
    public final Node getContent() { return web_content.get(); }
    public final void setContent(Node value) { web_content.set(value); }
    /** Whether a click on it closes the menu. */
    public final BooleanProperty hideOnClickProperty() { return web_hideOnClick; }
    public final boolean isHideOnClick() { return web_hideOnClick.get(); }
    public final void setHideOnClick(boolean value) { web_hideOnClick.set(value); }
}
