package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.MenuBarButton;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ContextMenuCss;
import jfx2web.modena.MenuBarCss;

/** A row of menus. Left and Right move between them, also while one is open; with one open, pointing at another opens that. */
public class MenuBar extends Control {
    final ObservableList<Menu> menus = FXCollections.observableArrayList();
    private final Map<Menu, MenuBarButton> buttons = new IdentityHashMap<>();
    private final Slot container = new Slot("container").display("flex");

    public MenuBar(Menu... menus) {
        getStyleClass().add("menu-bar");
        Theme.needs("context-menu", ContextMenuCss::rules);
        Theme.needs("menu-bar", MenuBarCss::rules);
        getChildren().add(container);
        this.menus.addListener((ListChangeListener<Menu>) c -> rebuild());
        this.menus.addAll(menus);
        web_whenShown(el -> menus().forEach(this::accelerate));
    }

    private java.util.stream.Stream<MenuItem> menus() { return menus.stream().map(m -> (MenuItem) m); }

    private void accelerate(MenuItem item) {
        if (item instanceof Menu menu) menu.getItems().forEach(this::accelerate);
        var keys = item.getAccelerator();
        if (keys != null && getScene() != null) getScene().getAccelerators().put(keys, item::fire);
    }

    private void rebuild() {
        buttons.keySet().removeIf(menu -> {
            if (menus.contains(menu)) return false;
            menu.hide();
            return true;
        });
        var all = new ArrayList<Node>();
        for (var menu : menus) all.add(buttons.computeIfAbsent(menu, m -> new MenuBarButton(this, m)));
        web_sync(container.getChildren(), all);
        for (var i = 0; i < all.size(); i++) ((MenuBarButton) all.get(i)).tabStop.set(i == 0);
    }

    public boolean web_showingAny() { return menus.stream().anyMatch(Menu::isShowing); }

    public void web_open(MenuBarButton button, boolean byKey) {
        for (var other : menus) if (other != button.menu) other.hide();
        if (button.menu.items.isEmpty() || button.isDisable()) return;
        stop(button);
        var popup = button.menu.web_popup();
        popup.sideways = by -> {
            var next = neighbour(button, by);
            if (next != null) web_open(next, true);
        };
        button.requestFocus();
        button.menu.show();
        if (byKey) popup.web_focusFirst();
        else popup.web_focusMenu();
    }

    public void web_focus(MenuBarButton from, int by) {
        var next = neighbour(from, by);
        if (next == null) return;
        stop(next);
        next.requestFocus();
    }

    private void stop(MenuBarButton at) { buttons.values().forEach(b -> b.tabStop.set(b == at)); }

    private MenuBarButton neighbour(MenuBarButton from, int by) {
        List<MenuBarButton> all = menus.stream().map(buttons::get).filter(b -> b.menu.isVisible() && !b.menu.isDisable()).toList();
        if (all.isEmpty()) return null;
        return all.get(Math.floorMod(all.indexOf(from) + by, all.size()));
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() { return div(attr("role", "menubar"), web_childrenFragment()); }

    /** Accepted and without effect: a browser page has no system menu bar. */
    public final BooleanProperty useSystemMenuBarProperty() {
        if (useSystemMenuBar == null) useSystemMenuBar = new SimpleBooleanProperty(this, "useSystemMenuBar");
        return useSystemMenuBar;
    }
    public final boolean isUseSystemMenuBar() { return useSystemMenuBar != null && useSystemMenuBar.get(); }
    public final void setUseSystemMenuBar(boolean value) { useSystemMenuBarProperty().set(value); }
    private BooleanProperty useSystemMenuBar;

    public final ObservableList<Menu> getMenus() { return menus; }
}
