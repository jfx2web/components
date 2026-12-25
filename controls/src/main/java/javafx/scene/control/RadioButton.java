package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import jfx2web.modena.FxNativeCss;
import jfx2web.modena.RadioButtonCss;

/** A toggle shown as a dot in a circle. In a group, firing the selected one leaves it selected. */
public class RadioButton extends ToggleButton {
    private JSObject radio;

    public RadioButton() { this(""); }

    public RadioButton(String text) {
        super(text);
        getStyleClass().setAll("radio-button");
        Theme.needs("fx-native", FxNativeCss::rules);
        Theme.needs("radio-button", RadioButtonCss::rules);
    }

    public RadioButton(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return label(input(typeRadio(), class_("fx-native"), Bind.disabled(disableProperty()), Bind.element("radio", el -> radio = el),
                Bind.attr("name", toggleGroup.map(g -> g.name)),
                Bind.flag("checked", selected),
                onclick(this::fire)),
            span(class_("radio"), span(class_("dot"))), web_content(), Bind.pseudoClass("selected", selected));
    }

    @Override
    public void fire() {
        if (getToggleGroup() == null || !isSelected()) super.fire();
        if (radio != null) Dom.flag(radio, "checked", isSelected());
    }

    @Override public void requestFocus() { if (radio != null) Dom.focus(radio); }
}
