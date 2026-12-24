package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import luvsfx.modena.FxNativeCss;
import luvsfx.modena.RadioButtonCss;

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
    protected MutableElement_I<?> render() {
        return label(input(typeRadio(), class_("fx-native"), Bind.disabled(disable), new OnAttach("radio", el -> radio = el),
                Bind.attr("name", toggleGroup.map(g -> g.name)),
                new Binding("checked", selected, (el, v) -> Dom.flag(el, "checked", Boolean.TRUE.equals(v))),
                onclick(this::fire)),
            span(class_("radio"), span(class_("dot"))), content(), Pseudo.of("selected", selected));
    }

    @Override
    public void fire() {
        if (getToggleGroup() == null || !isSelected()) super.fire();
        if (radio != null) Dom.flag(radio, "checked", isSelected());
    }

    @Override public void requestFocus() { if (radio != null) Dom.focus(radio); }
}
