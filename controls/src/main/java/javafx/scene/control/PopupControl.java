package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Live;
import jfx2web.PopupDom;
import jfx2web.StageWindow;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.stage.PopupWindow;
import javafx.stage.WindowEvent;
import org.teavm.jso.JSObject;

/**
 * What floats over the page in the browser's top layer: context menus, combo lists, tooltips. Screen coordinates are
 * those of the browser's window. A press outside closes it (autoHide), and if the focus was in it, it goes back to
 * where it was. What is showing stays strongly reachable from here.
 */
public class PopupControl extends PopupWindow {
    private static final List<PopupControl> OPEN = new ArrayList<>();
    private static boolean watching;

    final Node root;
    /** The popup this one was opened from; it closes with it. */
    PopupControl parentPopup;
    /** A press on this element does not close the popup: the opener toggles it itself. */
    private JSObject keeper;
    private JSObject returnTo;

    PopupControl(Node root) {
        this.root = root;
        setAutoHide(true);
        web_x.addListener(o -> move());
        web_y.addListener(o -> move());
        web_opacity.addListener((o, was, now) -> root.setOpacity(now.doubleValue()));
    }

    private void move() { if (isShowing() && !Double.isNaN(web_x.get()) && !Double.isNaN(web_y.get())) PopupDom.placeAt(root.web_element(), web_x.get(), web_y.get()); }

    @Override public double getX() { return isShowing() ? StageWindow.measure(root.web_element(), "left") : super.getX(); }
    @Override public double getY() { return isShowing() ? StageWindow.measure(root.web_element(), "top") : super.getY(); }
    @Override public double getWidth() { return isShowing() ? StageWindow.measure(root.web_element(), "width") : super.getWidth(); }
    @Override public double getHeight() { return isShowing() ? StageWindow.measure(root.web_element(), "height") : super.getHeight(); }

    /** Shows the popup from this owner; {@code place} positions the element. {@code opener} keeps it open when pressed and gets the focus back. */
    void web_open(Node owner, boolean opener, Consumer<JSObject> place) {
        if (isShowing()) {
            place.accept(root.web_element());
            return;
        }
        web_tell(WindowEvent.WINDOW_SHOWING);
        watch();
        var from = owner == null ? null : owner.web_element();
        keeper = opener ? from : null;
        returnTo = opener ? from : PopupDom.focused();
        PopupDom.open(Live.create(root), from);
        place.accept(root.web_element());
        OPEN.add(this);
        web_shows(true);
        web_tell(WindowEvent.WINDOW_SHOWN);
    }

    @Override public void hide() {
        if (!isShowing()) return;
        web_tell(WindowEvent.WINDOW_HIDING);
        for (var other : new ArrayList<>(OPEN)) if (other.parentPopup == this) other.hide();
        var refocus = PopupDom.holdsFocus(root.web_element());
        OPEN.remove(this);
        PopupDom.close(root.web_element());
        web_shows(false);
        if (refocus) PopupDom.focus(returnTo);
        web_tell(WindowEvent.WINDOW_HIDDEN);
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
}
