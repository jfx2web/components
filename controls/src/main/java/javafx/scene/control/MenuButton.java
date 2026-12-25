package javafx.scene.control;

import javafx.geometry.Side;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Binding;
import jfx2web.PopupDom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.MenuButtonCss;
import org.teavm.jso.JSObject;

/** A button that opens a menu. */
public class MenuButton extends ButtonBase {
    final ObservableList<MenuItem> items = FXCollections.observableArrayList();
    final ObjectProperty<Side> popupSide = new SimpleObjectProperty<>(this, "popupSide", Side.BOTTOM);
    final ContextMenu popup;

    public MenuButton() { this(""); }

    public MenuButton(String text) { this(text, null); }

    public MenuButton(String text, Node graphic, MenuItem... items) {
        super(text);
        setGraphic(graphic);
        this.items.addAll(items);
        popup = new ContextMenu(this.items);
        getStyleClass().add("menu-button");
        Theme.needs("menu-button", MenuButtonCss::rules);
    }

    public void show() {
        if (web_element() == null || isDisable()) return;
        popup.show(this, getPopupSide(), 0, 0);
    }

    public void hide() { popup.hide(); }

    void web_toggle() {
        if (popup.isShowing()) hide();
        else show();
    }

    /** Opens with the focus on the first item, as a key does. */
    void web_openByKey() {
        show();
        popup.web_focusFirst();
    }

    final Binding[] web_states() {
        return new Binding[] { Bind.pseudoClass("showing", popup.showingProperty()), Bind.pseudoClass("openvertically", popupSide.map(s -> s == Side.TOP || s == Side.BOTTOM)),
            Bind.attr("aria-expanded", popup.showingProperty()) };
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var el = button(typeButton(), attr("aria-haspopup", "menu"), span(class_("label"), web_content()), span(class_("arrow-button"), span(class_("arrow"))),
            Bind.element("menu-keys", this::keys));
        el.addAttributes(web_states());
        return el;
    }

    private void keys(JSObject el) {
        PopupDom.listen(el, "click", e -> web_toggle());
        PopupDom.listen(el, "keydown", e -> {
            var key = PopupDom.key(e);
            if (key.equals("Enter") || key.equals(" ") || key.equals("ArrowDown")) {
                PopupDom.prevent(e);
                web_openByKey();
            }
        });
    }

    public final ObservableList<MenuItem> getItems() { return items; }
    public final ObjectProperty<Side> popupSideProperty() { return popupSide; }
    public final Side getPopupSide() { return popupSide.get(); }
    public final void setPopupSide(Side value) { popupSide.set(value); }
    public final ReadOnlyBooleanProperty showingProperty() { return popup.showingProperty(); }
    public final boolean isShowing() { return popup.isShowing(); }
}
