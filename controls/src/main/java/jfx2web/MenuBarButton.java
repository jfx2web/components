package jfx2web;

import javafx.geometry.Side;
import javafx.scene.control.Labeled;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The button of one menu in a {@link MenuBar}. */
public final class MenuBarButton extends Labeled {
    final MenuBar bar;
    public final Menu menu;
    /** The one button of the bar the Tab key reaches. */
    public final BooleanProperty tabStop = new SimpleBooleanProperty(this, "tabStop");

    public MenuBarButton(MenuBar bar, Menu menu) {
        super("");
        this.bar = bar;
        this.menu = menu;
        getStyleClass().addAll("menu-button", "menu");
        web_text.bind(menu.web_text);
        web_graphic.bind(menu.web_graphic);
        disableProperty().bind(menu.web_disable);
        managedProperty().bind(menu.web_visible);
        idProperty().bind(menu.web_id);
        menu.web_anchor = this;
        menu.web_side = Side.BOTTOM;
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return button(typeButton(), attr("role", "menuitem"), Bind.attr("tabindex", tabStop.map(t -> t ? "0" : "-1")), Bind.pseudoClass("showing", menu.web_showing),
            span(class_("label"), web_content()), span(class_("arrow-button"), span(class_("arrow"))), Bind.element("bar-button", this::listen));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            if (menu.isShowing()) menu.hide();
            else bar.web_open(this, false);
        });
        PopupDom.listen(el, "mouseenter", e -> { if (bar.web_showingAny() && !menu.isShowing()) bar.web_open(this, false); });
        PopupDom.listen(el, "keydown", e -> {
            switch (PopupDom.key(e)) {
                case "Enter", " ", "ArrowDown" -> bar.web_open(this, true);
                case "ArrowRight" -> bar.web_focus(this, 1);
                case "ArrowLeft" -> bar.web_focus(this, -1);
                default -> { return; }
            }
            PopupDom.prevent(e);
        });
    }
}
