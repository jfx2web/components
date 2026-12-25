package javafx.scene.control;

import javafx.scene.layout.Region;
import jfx2web.PopupDom;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/** A node the user interacts with. A page that never gives a control a tooltip or context menu carries neither. */
public abstract class Control extends Region {
    private ObjectProperty<ContextMenu> contextMenu;
    private ObjectProperty<Tooltip> tooltip;

    @Override protected boolean web_traversableByDefault() { return true; }

    /** Opened by a right click or the context menu key on this control. */
    public final ObjectProperty<ContextMenu> contextMenuProperty() {
        if (contextMenu == null) {
            contextMenu = new SimpleObjectProperty<>(this, "contextMenu");
            web_whenShown(el -> PopupDom.listen(el, "contextmenu", e -> {
                var menu = contextMenu.get();
                if (menu == null || isDisable()) return;
                PopupDom.prevent(e);
                menu.show(this, PopupDom.x(e), PopupDom.y(e));
            }));
        }
        return contextMenu;
    }

    public final ContextMenu getContextMenu() { return contextMenu == null ? null : contextMenu.get(); }
    public final void setContextMenu(ContextMenu value) { contextMenuProperty().set(value); }

    public final ObjectProperty<Tooltip> tooltipProperty() {
        if (tooltip == null) {
            tooltip = new SimpleObjectProperty<>(this, "tooltip");
            tooltip.addListener((o, was, now) -> {
                if (now != null) Tooltip.install(this, now);
                else Tooltip.uninstall(this, was);
            });
        }
        return tooltip;
    }

    public final Tooltip getTooltip() { return tooltip == null ? null : tooltip.get(); }
    public final void setTooltip(Tooltip value) { tooltipProperty().set(value); }
}
