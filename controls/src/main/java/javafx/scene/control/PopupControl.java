package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Live;
import jfx2web.PopupDom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import org.teavm.jso.JSObject;

/**
 * What floats over the page in the browser's top layer: context menus, combo lists, tooltips. Screen coordinates are
 * those of the browser's window. A press outside closes it (autoHide), and if the focus was in it, it goes back to
 * where it was. What is showing stays strongly reachable from here.
 */
public class PopupControl {
    private static final List<PopupControl> OPEN = new ArrayList<>();
    private static boolean watching;

    final Node root;
    final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    final BooleanProperty autoHide = new SimpleBooleanProperty(this, "autoHide", true);
    final ObjectProperty<EventHandler<Event>> onShowing = new SimpleObjectProperty<>(this, "onShowing");
    final ObjectProperty<EventHandler<Event>> onShown = new SimpleObjectProperty<>(this, "onShown");
    final ObjectProperty<EventHandler<Event>> onHiding = new SimpleObjectProperty<>(this, "onHiding");
    final ObjectProperty<EventHandler<Event>> onHidden = new SimpleObjectProperty<>(this, "onHidden");
    /** The popup this one was opened from; it closes with it. */
    PopupControl parentPopup;
    /** A press on this element does not close the popup: the opener toggles it itself. */
    private JSObject keeper;
    private JSObject returnTo;

    PopupControl(Node root) { this.root = root; }

    /** Shows the popup from this owner; {@code place} positions the element. {@code opener} keeps it open when pressed and gets the focus back. */
    void web_open(Node owner, boolean opener, Consumer<JSObject> place) {
        if (showing.get()) {
            place.accept(root.web_element());
            return;
        }
        fire(onShowing);
        watch();
        var from = owner == null ? null : owner.web_element();
        keeper = opener ? from : null;
        returnTo = opener ? from : PopupDom.focused();
        PopupDom.open(Live.create(root), from);
        place.accept(root.web_element());
        OPEN.add(this);
        showing.set(true);
        fire(onShown);
    }

    public void hide() {
        if (!showing.get()) return;
        fire(onHiding);
        for (var other : new ArrayList<>(OPEN)) if (other.parentPopup == this) other.hide();
        var refocus = PopupDom.holdsFocus(root.web_element());
        OPEN.remove(this);
        PopupDom.close(root.web_element());
        showing.set(false);
        if (refocus) PopupDom.focus(returnTo);
        fire(onHidden);
    }

    private void fire(ObjectProperty<EventHandler<Event>> handler) {
        if (handler.get() != null) handler.get().handle(new Event(this, null, Event.ANY));
    }

    private static void watch() {
        if (watching) return;
        watching = true;
        PopupDom.watch(PopupControl::pressed);
    }

    /** From the newest down, until one that the press belongs to. */
    private static void pressed(JSObject target) {
        var all = new ArrayList<>(OPEN);
        for (var i = all.size() - 1; i >= 0; i--) {
            var popup = all.get(i);
            if (PopupDom.contains(popup.root.web_element(), target) || PopupDom.contains(popup.keeper, target)) return;
            if (popup.isAutoHide()) popup.hide();
        }
    }

    public final ReadOnlyBooleanProperty showingProperty() { return showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return showing.get(); }
    public final BooleanProperty autoHideProperty() { return autoHide; }
    public final boolean isAutoHide() { return autoHide.get(); }
    public final void setAutoHide(boolean value) { autoHide.set(value); }
    public final void setOnShowing(EventHandler<Event> value) { onShowing.set(value); }
    public final void setOnShown(EventHandler<Event> value) { onShown.set(value); }
    public final void setOnHiding(EventHandler<Event> value) { onHiding.set(value); }
    public final void setOnHidden(EventHandler<Event> value) { onHidden.set(value); }
}
