package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;

/** A box the user ticks, with its text beside it: a label around a checkbox input. */
public class CheckBox extends Labeled {
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected", false);

    public CheckBox() { this(""); }

    public CheckBox(String text) {
        super(text);
        getStyleClass().add("check-box");
    }

    @Override
    protected MutableElement_I<?> render() {
        return label(input(typeCheckbox(), Bind.disabled(disable),
                new Binding("checked", selected, (el, v) -> Dom.flag(el, "checked", Boolean.TRUE.equals(v))),
                onchange(e -> selected.set(e.checked()))),
            content());
    }

    public final BooleanProperty selectedProperty() { return selected; }
    public final boolean isSelected() { return selected.get(); }
    public final void setSelected(boolean value) { selected.set(value); }
}
