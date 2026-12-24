package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The button of one menu in a {@link MenuBar}. */
final class MenuBarButton extends Labeled {
    final MenuBar bar;
    final Menu menu;
    /** The one button of the bar the Tab key reaches. */
    final BooleanProperty tabStop = new SimpleBooleanProperty(this, "tabStop");

    MenuBarButton(MenuBar bar, Menu menu) {
        super("");
        this.bar = bar;
        this.menu = menu;
        getStyleClass().addAll("menu-button", "menu");
        text.bind(menu.text);
        graphic.bind(menu.graphic);
        disableProperty().bind(menu.disable);
        managedProperty().bind(menu.visible);
        idProperty().bind(menu.id);
        menu.anchor = this;
        menu.side = Side.BOTTOM;
    }

    @Override
    protected MutableElement_I<?> render() {
        return button(typeButton(), attr("role", "menuitem"), Bind.attr("tabindex", tabStop.map(t -> t ? "0" : "-1")), Bind.pseudoClass("showing", menu.showing),
            span(class_("label"), content()), span(class_("arrow-button"), span(class_("arrow"))), Bind.element("bar-button", this::listen));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            if (menu.isShowing()) menu.hide();
            else bar.open(this, false);
        });
        PopupDom.listen(el, "mouseenter", e -> { if (bar.showingAny() && !menu.isShowing()) bar.open(this, false); });
        PopupDom.listen(el, "keydown", e -> {
            switch (PopupDom.key(e)) {
                case "Enter", " ", "ArrowDown" -> bar.open(this, true);
                case "ArrowRight" -> bar.focus(this, 1);
                case "ArrowLeft" -> bar.focus(this, -1);
                default -> { return; }
            }
            PopupDom.prevent(e);
        });
    }
}
