package javafx.scene.control;

import javafx.geometry.Side;
import javafx.scene.Node;
import jfx2web.PopupDom;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;

/** A menu item that opens further items: a menu of a {@link MenuBar}, or a submenu. */
public class Menu extends MenuItem {
    final ObservableList<MenuItem> items = FXCollections.observableArrayList();
    public final ReadOnlyBooleanWrapper web_showing = new ReadOnlyBooleanWrapper(this, "showing");
    private EventHandler<Event> onShowing, onHidden;
    private ContextMenu popup;
    /** What the menu is opened beside (its row, or its button in the bar), and on which side. */
    public Node web_anchor;
    public Side web_side = Side.RIGHT;

    public Menu() { this(""); }

    public Menu(String text) {
        super(text);
        getStyleClass().add("menu");
    }

    public Menu(String text, Node graphic, MenuItem... items) {
        this(text);
        setGraphic(graphic);
        this.items.addAll(items);
    }

    ContextMenu web_popup() {
        if (popup == null) {
            popup = new ContextMenu(items);
            popup.showingProperty().addListener((o, was, now) -> {
                web_showing.set(now);
                var handler = now ? onShowing : onHidden;
                if (handler != null) handler.handle(new Event(this, null, Event.ANY));
            });
        }
        return popup;
    }

    /** Opens the menu beside its row or button; does nothing while the menu is not shown anywhere. */
    public void show() {
        if (web_anchor == null || web_anchor.web_element() == null || isDisable() || items.isEmpty()) return;
        var menu = web_popup();
        menu.web_open(web_anchor, true, el -> PopupDom.placeBy(el, web_anchor.web_element(), web_side.name(), 0, web_side == Side.RIGHT ? -4 : 0, false));
    }

    public void hide() { if (popup != null) popup.hide(); }

    public final ObservableList<MenuItem> getItems() { return items; }
    public final ReadOnlyBooleanProperty showingProperty() { return web_showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return web_showing.get(); }
    public final void setOnShowing(EventHandler<Event> value) { onShowing = value; }
    public final void setOnHidden(EventHandler<Event> value) { onHidden = value; }
}
