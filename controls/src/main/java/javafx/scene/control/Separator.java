package javafx.scene.control;

import javafx.geometry.Orientation;
import jfx2web.Bind;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.SeparatorCss;

/** A line between groups of controls. */
public class Separator extends Control {
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);

    public Separator() { this(Orientation.HORIZONTAL); }

    public Separator(Orientation orientation) {
        this.orientation.set(orientation);
        getStyleClass().add("separator");
        Theme.needs("separator", SeparatorCss::rules);
    }

    @Override public boolean web_fillsWidth() { return getOrientation() == Orientation.HORIZONTAL; }
    @Override public boolean web_fillsHeight() { return getOrientation() == Orientation.VERTICAL; }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(div(class_("line")), role("separator"), Bind.attr("aria-orientation", orientation.map(o -> o.name().toLowerCase())),
            Bind.pseudoClass("horizontal", orientation.map(o -> o == Orientation.HORIZONTAL)),
            Bind.pseudoClass("vertical", orientation.map(o -> o == Orientation.VERTICAL)));
    }

    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation value) { orientation.set(value); }
}
