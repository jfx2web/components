package javafx.scene.control;

import javafx.geometry.Orientation;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.PopupDom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import jfx2web.modena.FxNativeCss;
import jfx2web.modena.SliderCss;

/** A value picked along a track: a hidden native range input (mouse, touch, keys) under the track and thumb that show it. */
public class Slider extends Control {
    final DoubleProperty min = new SimpleDoubleProperty(this, "min", 0);
    final DoubleProperty max = new SimpleDoubleProperty(this, "max", 100);
    final DoubleProperty value = new SimpleDoubleProperty(this, "value", 0);
    final DoubleProperty blockIncrement = new SimpleDoubleProperty(this, "blockIncrement", 10);
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);
    private JSObject range;

    public Slider() { this(0, 100, 0); }

    public Slider(double min, double max, double value) {
        this.max.set(max);
        this.min.set(min);
        this.value.set(value);
        clamp();
        this.value.addListener(o -> clamp());
        this.min.addListener(o -> clamp());
        this.max.addListener(o -> clamp());
        getStyleClass().add("slider");
        Theme.needs("fx-native", FxNativeCss::rules);
        Theme.needs("slider", SliderCss::rules);
    }

    /** True while the user drags the thumb. */
    final BooleanProperty valueChanging = new SimpleBooleanProperty(this, "valueChanging");

    private void shown(JSObject el) {
        range = el;
        PopupDom.listen(el, "pointerdown", e -> valueChanging.set(true));
        for (var end : new String[] {"pointerup", "pointercancel", "change"}) PopupDom.listen(el, end, e -> valueChanging.set(false));
    }

    public final BooleanProperty valueChangingProperty() { return valueChanging; }
    public final boolean isValueChanging() { return valueChanging.get(); }
    public final void setValueChanging(boolean v) { valueChanging.set(v); }

    private void clamp() {
        if (value.isBound()) return;
        var v = Math.max(getMin(), Math.min(getMax(), getValue()));
        if (v != getValue()) value.set(v);
    }

    @Override public boolean web_fillsWidth() { return getOrientation() == Orientation.HORIZONTAL; }
    @Override public boolean web_fillsHeight() { return getOrientation() == Orientation.VERTICAL; }

    @Override
    protected MutableElement_I<?> web_render() {
        var vertical = orientation.map(o -> o == Orientation.VERTICAL);
        var shown = Bindings.createStringBinding(() -> String.valueOf(getValue()), value, min, max);
        var fraction = Bindings.createObjectBinding(() -> getMax() > getMin() ? (getValue() - getMin()) / (getMax() - getMin()) : 0.0, value, min, max);
        return div(
            input(typeRange(), class_("fx-native"), step("any"), Bind.disabled(disableProperty()), Bind.element("range", this::shown),
                Bind.attr("min", min), Bind.attr("max", max), Bind.value(shown),
                Bind.attr("aria-orientation", orientation.map(o -> o.name().toLowerCase())),
                Bind.style("writing-mode", vertical.map(v -> v ? "vertical-lr" : null)),
                Bind.style("direction", vertical.map(v -> v ? "rtl" : null)),
                oninput(e -> value.set(Double.parseDouble(e.value()))), onkeydown(this::key)),
            div(class_("track")), div(class_("thumb")),
            Bind.style("--fx-value", fraction),
            Bind.pseudoClass("horizontal", vertical.map(v -> !v)), Bind.pseudoClass("vertical", vertical));
    }

    private void key(DomEvent e) {
        switch (e.key()) {
            case "ArrowLeft", "ArrowDown" -> decrement();
            case "ArrowRight", "ArrowUp" -> increment();
            default -> { return; }
        }
        e.preventDefault();
    }

    public void increment() { setValue(Math.min(getMax(), getValue() + getBlockIncrement())); }
    public void decrement() { setValue(Math.max(getMin(), getValue() - getBlockIncrement())); }

    @Override public void requestFocus() { if (range != null) Dom.focus(range); }

    public final DoubleProperty minProperty() { return min; }
    public final double getMin() { return min.get(); }
    public final void setMin(double v) { min.set(v); }
    public final DoubleProperty maxProperty() { return max; }
    public final double getMax() { return max.get(); }
    public final void setMax(double v) { max.set(v); }
    public final DoubleProperty valueProperty() { return value; }
    public final double getValue() { return value.get(); }
    public final void setValue(double v) { value.set(v); }
    public final DoubleProperty blockIncrementProperty() { return blockIncrement; }
    public final double getBlockIncrement() { return blockIncrement.get(); }
    public final void setBlockIncrement(double v) { blockIncrement.set(v); }
    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation v) { orientation.set(v); }
}
