package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import jfx2web.modena.FxNativeCss;
import jfx2web.modena.CheckBoxCss;

/** A box the user ticks, with its text beside it: a label around a hidden native checkbox and the box that shows it. */
public class CheckBox extends ButtonBase {
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected", false);
    final BooleanProperty indeterminate = new SimpleBooleanProperty(this, "indeterminate", false);
    final BooleanProperty allowIndeterminate = new SimpleBooleanProperty(this, "allowIndeterminate", false);
    private JSObject box;

    public CheckBox() { this(""); }

    public CheckBox(String text) {
        super(text);
        getStyleClass().add("check-box");
        Theme.needs("fx-native", FxNativeCss::rules);
        Theme.needs("check-box", CheckBoxCss::rules);
    }

    public CheckBox(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return label(input(typeCheckbox(), class_("fx-native"), Bind.disabled(disableProperty()), Bind.element("box", el -> box = el),
                Bind.flag("checked", selected),
                Bind.flag("indeterminate", indeterminate),
                onclick(this::fire)),
            span(class_("box"), span(class_("mark"))), web_content(),
            Bind.pseudoClass("selected", selected), Bind.pseudoClass("indeterminate", indeterminate), Bind.pseudoClass("determinate", indeterminate.not()));
    }

    /** As in JavaFX: with allowIndeterminate, unticked, then indeterminate, then ticked. */
    @Override
    public void fire() {
        if (isDisable()) return;
        if (!isAllowIndeterminate()) {
            setSelected(!isSelected());
            setIndeterminate(false);
        } else if (isIndeterminate()) {
            setSelected(true);
            setIndeterminate(false);
        } else if (isSelected()) setSelected(false);
        else setIndeterminate(true);
        // the click already changed the native box by its own rule; put back what the properties say
        if (box != null) {
            Dom.flag(box, "checked", isSelected());
            Dom.flag(box, "indeterminate", isIndeterminate());
        }
        super.fire();
    }

    @Override public void requestFocus() { if (box != null) Dom.focus(box); }

    public final BooleanProperty selectedProperty() { return selected; }
    public final boolean isSelected() { return selected.get(); }
    public final void setSelected(boolean value) { selected.set(value); }
    public final BooleanProperty indeterminateProperty() { return indeterminate; }
    public final boolean isIndeterminate() { return indeterminate.get(); }
    public final void setIndeterminate(boolean value) { indeterminate.set(value); }
    public final BooleanProperty allowIndeterminateProperty() { return allowIndeterminate; }
    public final boolean isAllowIndeterminate() { return allowIndeterminate.get(); }
    public final void setAllowIndeterminate(boolean value) { allowIndeterminate.set(value); }
}
