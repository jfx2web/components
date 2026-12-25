package javafx.scene.control;

import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import jfx2web.Dom;
import jfx2web.Live;
import jfx2web.MenuRow;
import jfx2web.PopupDom;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import jfx2web.modena.ContextMenuCss;
import org.teavm.jso.JSObject;

/** A menu in a popup: of a control (right click), of a menu button, of a menu of the bar, or a submenu. Keys as in JavaFX. */
public class ContextMenu extends PopupControl {
    final ObservableList<MenuItem> items;
    private final Slot box;
    private final Map<MenuItem, MenuRow> rows = new IdentityHashMap<>();
    /** Left and Right in a menu of a menu bar move to the neighbouring menu. */
    IntConsumer sideways;

    public ContextMenu(MenuItem... items) { this(FXCollections.observableArrayList(items)); }

    ContextMenu(ObservableList<MenuItem> items) {
        super(new Slot("context-menu", attr("tabindex", "-1"), attr("role", "menu")));
        box = (Slot) root;
        this.items = items;
        Theme.needs("context-menu", ContextMenuCss::rules);
        items.addListener((ListChangeListener<MenuItem>) c -> rebuild());
        rebuild();
        box.web_whenShown(el -> PopupDom.listen(el, "keydown", e -> {
            if (key(PopupDom.key(e))) PopupDom.prevent(e);
        }));
    }

    private void rebuild() {
        rows.keySet().removeIf(item -> !items.contains(item));
        var all = new ArrayList<Node>();
        for (var item : items) all.add(rows.computeIfAbsent(item, i -> new MenuRow(this, i)));
        Parent.web_sync(box.getChildren(), all);
    }

    /** At a point of the window, as a right click opens it. */
    public void show(Node anchor, double screenX, double screenY) {
        web_open(anchor, false, el -> PopupDom.placeAt(el, screenX, screenY));
        web_focusMenu();
    }

    public void show(Node anchor, Side side, double dx, double dy) {
        web_open(anchor, true, el -> PopupDom.placeBy(el, anchor.web_element(), side.name(), dx, dy, false));
        web_focusMenu();
    }

    /** The tick column is there for all rows as soon as one row can be ticked. */
    @Override
    void web_open(Node owner, boolean opener, Consumer<JSObject> place) {
        var marks = items.stream().anyMatch(i -> i instanceof CheckMenuItem || i instanceof RadioMenuItem);
        Dom.word(Live.create(box), "data-fx", "marks", marks);
        super.web_open(owner, opener, place);
    }

    void web_focusMenu() { box.requestFocus(); }

    void web_focusFirst() { step(-1, 1); }

    private List<MenuRow> reachable() { return items.stream().map(rows::get).filter(MenuRow::reachable).toList(); }

    private MenuRow focusedRow() {
        var at = PopupDom.focused();
        for (var row : rows.values()) if (row.web_element() != null && PopupDom.contains(row.web_element(), at)) return row;
        return null;
    }

    private void step(int from, int by) {
        var all = reachable();
        if (all.isEmpty()) return;
        var i = from < 0 ? (by > 0 ? 0 : all.size() - 1) : Math.floorMod(from + by, all.size());
        all.get(i).requestFocus();
    }

    private boolean key(String key) {
        var row = focusedRow();
        var at = row == null ? -1 : reachable().indexOf(row);
        switch (key) {
            case "ArrowDown" -> step(at, 1);
            case "ArrowUp" -> step(at, -1);
            case "Home" -> step(-1, 1);
            case "End" -> step(-1, -1);
            case "ArrowRight" -> {
                if (row != null && row.item instanceof Menu sub) web_openSubmenu(sub, true);
                else top().move(1);
            }
            case "ArrowLeft" -> {
                if (parentPopup instanceof ContextMenu) hide();
                else move(-1);
            }
            case "Enter", " " -> { if (row != null) web_activate(row, true); }
            case "Escape" -> hide();
            case "Tab" -> top().hide();
            default -> { return false; }
        }
        return true;
    }

    private void move(int by) { if (sideways != null) sideways.accept(by); }

    private ContextMenu top() { return parentPopup instanceof ContextMenu parent ? parent.top() : this; }

    public void web_activate(MenuRow row, boolean byKey) {
        if (!row.reachable()) return;
        if (row.item instanceof Menu sub) {
            web_openSubmenu(sub, byKey);
            return;
        }
        top().hide();
        row.item.fire();
    }

    public void web_openSubmenu(Menu sub, boolean focus) {
        if (sub.items.isEmpty()) return;
        sub.web_popup().parentPopup = this;
        sub.show();
        if (focus) sub.web_popup().web_focusFirst();
    }

    public void web_closeSubmenus(MenuItem except) {
        for (var item : items) if (item != except && item instanceof Menu sub) sub.hide();
    }

    public final ObservableList<MenuItem> getItems() { return items; }
}
