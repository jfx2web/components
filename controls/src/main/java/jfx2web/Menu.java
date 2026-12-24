package jfx2web;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;

/** A menu item that opens further items: a menu of a {@link MenuBar}, or a submenu. */
public class Menu extends MenuItem {
    final ObservableList<MenuItem> items = FXCollections.observableArrayList();
    final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    private EventHandler<Event> onShowing, onHidden;
    private ContextMenu popup;
    /** What the menu is opened beside (its row, or its button in the bar), and on which side. */
    Node anchor;
    Side side = Side.RIGHT;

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

    ContextMenu popup() {
        if (popup == null) {
            popup = new ContextMenu(items);
            popup.showing.addListener((o, was, now) -> {
                showing.set(now);
                var handler = now ? onShowing : onHidden;
                if (handler != null) handler.handle(new Event(this, null, Event.ANY));
            });
        }
        return popup;
    }

    /** Opens the menu beside its row or button; does nothing while the menu is not shown anywhere. */
    public void show() {
        if (anchor == null || anchor.element() == null || isDisable() || items.isEmpty()) return;
        var menu = popup();
        menu.open(anchor, true, el -> PopupDom.placeBy(el, anchor.element(), side.name(), 0, side == Side.RIGHT ? -4 : 0, false));
    }

    public void hide() { if (popup != null) popup.hide(); }

    public final ObservableList<MenuItem> getItems() { return items; }
    public final ReadOnlyBooleanProperty showingProperty() { return showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return showing.get(); }
    public final void setOnShowing(EventHandler<Event> value) { onShowing = value; }
    public final void setOnHidden(EventHandler<Event> value) { onHidden = value; }
}
