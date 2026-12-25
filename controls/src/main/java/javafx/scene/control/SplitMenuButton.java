package javafx.scene.control;

import jfx2web.Bind;
import jfx2web.PopupDom;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** A button with an action of its own and, on its arrow, a menu. Enter and Space fire it; ArrowDown opens the menu. */
public class SplitMenuButton extends MenuButton {
    public SplitMenuButton(MenuItem... items) {
        super("", null, items);
        getStyleClass().setAll("split-menu-button");
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var el = div(Bind.attr("tabindex", disableProperty().map(d -> d ? "-1" : "0")), attr("role", "button"),
            span(class_("label"), web_content(), Bind.element("split-label", this::label)),
            span(class_("arrow-button"), span(class_("arrow")), Bind.element("split-arrow", this::arrow)),
            Bind.element("split-keys", this::keys));
        el.addAttributes(web_states());
        return el;
    }

    private void label(JSObject el) {
        PopupDom.listen(el, "click", e -> {
            hide();
            fire();
        });
    }

    private void arrow(JSObject el) { PopupDom.listen(el, "click", e -> web_toggle()); }

    private void keys(JSObject el) {
        PopupDom.listen(el, "keydown", e -> {
            var key = PopupDom.key(e);
            if (key.equals("ArrowDown")) web_openByKey();
            else if (key.equals("Enter") || key.equals(" ")) fire();
            else return;
            PopupDom.prevent(e);
        });
    }
}
