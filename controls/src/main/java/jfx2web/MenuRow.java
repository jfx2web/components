package jfx2web;

import javafx.application.Platform;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Labeled;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** How one {@link MenuItem} looks in its menu: tick column, graphic, text, submenu arrow. */
public final class MenuRow extends Labeled {
    public final MenuItem item;
    final ContextMenu menu;

    public MenuRow(ContextMenu menu, MenuItem item) {
        super("");
        this.menu = menu;
        this.item = item;
        web_text.bind(item.web_text);
        web_graphic.bind(item.web_graphic);
        disableProperty().bind(item.web_disable);
        managedProperty().bind(item.web_visible);
        idProperty().bind(item.web_id);
        Bindings.bindContent(getStyleClass(), item.web_styleClass);
        if (item instanceof Menu sub) sub.web_anchor = this;
    }

    public boolean reachable() { return !(item instanceof SeparatorMenuItem) && item.isVisible() && !item.isDisable(); }

    @Override
    protected MutableElement_I<?> web_render() {
        if (item instanceof SeparatorMenuItem) return div(attr("role", "separator"), new Separator().web_fragment());
        if (item instanceof CustomMenuItem c) return div(attr("tabindex", "-1"), attr("role", "menuitem"), div(class_("left-container")), custom(c), Bind.element("row", this::listen));
        var ticked = item instanceof CheckMenuItem c ? c.web_selected : item instanceof RadioMenuItem r ? r.web_selected : null;
        var el = div(attr("tabindex", "-1"), attr("role", item instanceof CheckMenuItem ? "menuitemcheckbox" : item instanceof RadioMenuItem ? "menuitemradio" : "menuitem"),
            div(class_("left-container"), div(class_(item instanceof RadioMenuItem ? "radio" : "check"))),
            web_content(),
            div(class_("right-container"), div(class_("arrow")), span(class_("accelerator-text"), Bind.element("accelerator", this::accelerator))),
            Bind.element("row", this::listen));
        if (ticked != null) el.addAttributes(Bind.pseudoClass("checked", ticked), Bind.attr("aria-checked", ticked));
        if (item instanceof Menu sub) el.addAttributes(Bind.pseudoClass("showing", sub.web_showing));
        return el;
    }

    /** The node of the app, in a box of its own that follows a change of it. */
    private static luvx.Frag_I<?> custom(CustomMenuItem item) {
        var box = new Slot("custom-content");
        box.show(item.getContent());
        item.web_content.addListener((o, was, now) -> box.show(now));
        return box.web_fragment();
    }

    private void accelerator(JSObject el) {
        var keys = item.web_accelerator;
        if (keys == null) return;
        write(el, keys.get());
        keys.addListener((o, was, now) -> write(el, now));
    }

    private static void write(JSObject el, KeyCombination keys) {
        if (keys != null) Dom.text(el, keys.getDisplayText().replace("Shortcut", Platform.web_isMac() ? "Meta" : "Ctrl"));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "mouseenter", e -> {
            if (!reachable()) return;
            PopupDom.focus(el);
            menu.web_closeSubmenus(item);
            if (item instanceof Menu sub) menu.web_openSubmenu(sub, false);
        });
        PopupDom.listen(el, "click", e -> { if (!(item instanceof CustomMenuItem c)) menu.web_activate(this, false); else if (c.isHideOnClick()) menu.web_activate(this, false); else c.fire(); });
    }
}
