package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** How one {@link MenuItem} looks in its menu: tick column, graphic, text, submenu arrow. */
final class MenuRow extends Labeled {
    final MenuItem item;
    final ContextMenu menu;

    MenuRow(ContextMenu menu, MenuItem item) {
        super("");
        this.menu = menu;
        this.item = item;
        text.bind(item.text);
        graphic.bind(item.graphic);
        disable.bind(item.disable);
        managed.bind(item.visible);
        id.bind(item.id);
        Bindings.bindContent(styleClass, item.styleClass);
        if (item instanceof Menu sub) sub.anchor = this;
    }

    boolean reachable() { return !(item instanceof SeparatorMenuItem) && item.isVisible() && !item.isDisable(); }

    @Override
    protected MutableElement_I<?> render() {
        if (item instanceof SeparatorMenuItem) return div(attr("role", "separator"), new Separator().fragment());
        var ticked = item instanceof CheckMenuItem c ? c.selected : item instanceof RadioMenuItem r ? r.selected : null;
        var el = div(attr("tabindex", "-1"), attr("role", item instanceof CheckMenuItem ? "menuitemcheckbox" : item instanceof RadioMenuItem ? "menuitemradio" : "menuitem"),
            div(class_("left-container"), div(class_(item instanceof RadioMenuItem ? "radio" : "check"))),
            content(),
            div(class_("right-container"), div(class_("arrow")), span(class_("accelerator-text"), new OnAttach("accelerator", this::accelerator))),
            new OnAttach("row", this::listen));
        if (ticked != null) el.addAttributes(Pseudo.of("checked", ticked), Bind.attr("aria-checked", ticked));
        if (item instanceof Menu sub) el.addAttributes(Pseudo.of("showing", sub.showing));
        return el;
    }

    private void accelerator(JSObject el) {
        var keys = item.accelerator;
        if (keys == null) return;
        write(el, keys.get());
        keys.addListener((o, was, now) -> write(el, now));
    }

    private static void write(JSObject el, KeyCombination keys) {
        if (keys != null) Dom.text(el, keys.getDisplayText().replace("Shortcut", InputEvent.mac() ? "Meta" : "Ctrl"));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "mouseenter", e -> {
            if (!reachable()) return;
            PopupDom.focus(el);
            menu.closeSubmenus(item);
            if (item instanceof Menu sub) menu.openSubmenu(sub, false);
        });
        PopupDom.listen(el, "click", e -> menu.activate(this, false));
    }
}
