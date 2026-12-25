package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ToggleButtonCss;

/** A button that stays selected until fired again. */
public class ToggleButton extends ButtonBase implements Toggle {
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected", false);
    final ObjectProperty<ToggleGroup> toggleGroup = new SimpleObjectProperty<>(this, "toggleGroup");
    private Object userData;

    public ToggleButton() { this(""); }

    public ToggleButton(String text) {
        super(text);
        getStyleClass().add("toggle-button");
        Theme.needs("toggle-button", ToggleButtonCss::rules);
        selected.addListener((o, was, now) -> {
            var group = getToggleGroup();
            if (group == null) return;
            if (now) group.selectToggle(this);
            else if (group.getSelectedToggle() == this) group.selectToggle(null);
        });
        toggleGroup.addListener((o, was, now) -> {
            if (was != null) was.getToggles().remove(this);
            if (now != null && !now.getToggles().contains(this)) now.getToggles().add(this);
        });
    }

    public ToggleButton(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return button(typeButton(), web_content(), onclick(this::fire), Bind.pseudoClass("selected", selected), Bind.attr("aria-pressed", selected));
    }

    @Override
    public void fire() {
        if (isDisable()) return;
        setSelected(!isSelected());
        super.fire();
    }

    @Override public final ObjectProperty<ToggleGroup> toggleGroupProperty() { return toggleGroup; }
    @Override public final ToggleGroup getToggleGroup() { return toggleGroup.get(); }
    @Override public final void setToggleGroup(ToggleGroup value) { toggleGroup.set(value); }
    @Override public final BooleanProperty selectedProperty() { return selected; }
    @Override public final boolean isSelected() { return selected.get(); }
    @Override public final void setSelected(boolean value) { selected.set(value); }
    @Override public Object getUserData() { return userData; }
    @Override public void setUserData(Object value) { userData = value; }
}
