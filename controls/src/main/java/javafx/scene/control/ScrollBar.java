package javafx.scene.control;

import javafx.geometry.Orientation;
import jfx2web.Bind;
import jfx2web.Fraction;
import jfx2web.ScrollPart;
import jfx2web.ScrollStart;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ScrollBarCss;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * A scroll bar on its own, as in JavaFX: two arrows, a track and a thumb whose length is visibleAmount of the range. A
 * press on an arrow steps by unitIncrement, on the track by blockIncrement; the thumb is dragged. Arrow keys step too.
 */
public class ScrollBar extends Control {
    final DoubleProperty min = new SimpleDoubleProperty(this, "min", 0);
    final DoubleProperty max = new SimpleDoubleProperty(this, "max", 100);
    final DoubleProperty value = new SimpleDoubleProperty(this, "value", 0);
    final DoubleProperty visibleAmount = new SimpleDoubleProperty(this, "visibleAmount", 15);
    final DoubleProperty unitIncrement = new SimpleDoubleProperty(this, "unitIncrement", 1);
    final DoubleProperty blockIncrement = new SimpleDoubleProperty(this, "blockIncrement", 10);
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);

    public ScrollBar() {
        getStyleClass().add("scroll-bar");
        Theme.needs("scroll-bar", ScrollBarCss::rules);
    }

    @Override public boolean web_fillsWidth() { return getOrientation() == Orientation.HORIZONTAL; }
    @Override public boolean web_fillsHeight() { return getOrientation() == Orientation.VERTICAL; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    private double fraction() { return getMax() > getMin() ? Math.max(0, Math.min(1, (getValue() - getMin()) / (getMax() - getMin()))) : 0; }

    @Override
    protected MutableElement_I<?> web_render() {
        var vertical = orientation.map(o -> o == Orientation.VERTICAL);
        var at = Bindings.createStringBinding(() -> String.valueOf(fraction()), value, min, max);
        var rest = Bindings.createStringBinding(() -> String.valueOf(1 - fraction()), value, min, max);
        var length = Bindings.createStringBinding(() -> {
            var share = getMax() > getMin() ? Math.max(0.05, Math.min(1, getVisibleAmount() / (getMax() - getMin()))) : 1;
            return "calc((100% - 2.6em) * " + share + ")";
        }, min, max, visibleAmount);
        return div(attr("tabindex", "0"), attr("role", "scrollbar"), Bind.attr("aria-valuenow", value),
            styleAttr("align-items:stretch;touch-action:none;user-select:none;min-width:15px;min-height:15px"),
            Bind.style("flex-direction", vertical.map(v -> v ? "column" : "row")),
            Bind.pseudoClass("horizontal", vertical.map(v -> !v)), Bind.pseudoClass("vertical", vertical), Bind.element("drag", this::listen), onkeydown(this::key),
            button("decrement"), div(class_("before"), Bind.style("flex-grow", at), styleAttr("flex-basis:0")),
            div(class_("thumb"), Bind.style("flex-basis", length), styleAttr("flex-grow:0;flex-shrink:0")),
            div(class_("after"), Bind.style("flex-grow", rest), styleAttr("flex-basis:0")), button("increment"));
    }

    private static MutableElement_I<?> button(String which) {
        return div(class_(which + "-button"), styleAttr("flex:0 0 1.3em;display:grid;place-items:center"), div(class_(which + "-arrow")));
    }

    private void listen(JSObject el) {
        press(el, part -> {
            switch (part) {
                case "decrement-button" -> decrement();
                case "increment-button" -> increment();
                case "before" -> adjust(-getBlockIncrement());
                case "after" -> adjust(getBlockIncrement());
                default -> { }
            }
        }, () -> fraction(), to -> setValue(getMin() + Math.max(0, Math.min(1, to)) * (getMax() - getMin())));
    }

    @JSBody(params = {"bar", "pressed", "start", "moved"}, script = "bar.addEventListener('pointerdown', function (down) {"
        + " var part = down.target.closest('.thumb, .before, .after, .decrement-button, .increment-button'); if (!part || bar.hasAttribute('disabled') || down.button) return;"
        + " down.preventDefault(); bar.focus(); var name = part.classList[0];"
        + " if (name !== 'thumb') { pressed(name); return; }"
        + " var across = bar.getAttribute('data-fx').indexOf('horizontal') >= 0; var from = start(); var origin = across ? down.clientX : down.clientY;"
        + " var box = bar.getBoundingClientRect(); var handle = part.getBoundingClientRect(); var ends = bar.firstElementChild.getBoundingClientRect();"
        + " var room = across ? box.width - 2 * ends.width - handle.width : box.height - 2 * ends.height - handle.height;"
        + " function dragged(motion) { if (room > 0) moved(from + ((across ? motion.clientX : motion.clientY) - origin) / room); }"
        + " function released() { part.removeEventListener('pointermove', dragged); part.removeEventListener('pointerup', released); part.removeEventListener('pointercancel', released); }"
        + " part.setPointerCapture(down.pointerId); part.addEventListener('pointermove', dragged); part.addEventListener('pointerup', released); part.addEventListener('pointercancel', released); });")
    private static native void press(JSObject bar, ScrollPart pressed, ScrollStart start, Fraction moved);

    private void key(DomEvent e) {
        var across = getOrientation() == Orientation.HORIZONTAL;
        switch (e.key()) {
            case "ArrowLeft", "ArrowUp" -> { if (across != e.key().equals("ArrowLeft")) return; decrement(); }
            case "ArrowRight", "ArrowDown" -> { if (across != e.key().equals("ArrowRight")) return; increment(); }
            case "Home" -> setValue(getMin());
            case "End" -> setValue(getMax());
            default -> { return; }
        }
        e.preventDefault();
    }

    private void adjust(double by) {
        if (!isDisable()) setValue(Math.max(getMin(), Math.min(getMax(), getValue() + by)));
    }

    public void increment() { adjust(getUnitIncrement()); }
    public void decrement() { adjust(-getUnitIncrement()); }
    /** Moves the value to this share of the range. */
    public void adjustValue(double position) { adjust(getMin() + position * (getMax() - getMin()) - getValue()); }

    public final DoubleProperty minProperty() { return min; }
    public final double getMin() { return min.get(); }
    public final void setMin(double v) { min.set(v); }
    public final DoubleProperty maxProperty() { return max; }
    public final double getMax() { return max.get(); }
    public final void setMax(double v) { max.set(v); }
    public final DoubleProperty valueProperty() { return value; }
    public final double getValue() { return value.get(); }
    public final void setValue(double v) { value.set(v); }
    public final DoubleProperty visibleAmountProperty() { return visibleAmount; }
    public final double getVisibleAmount() { return visibleAmount.get(); }
    public final void setVisibleAmount(double v) { visibleAmount.set(v); }
    public final DoubleProperty unitIncrementProperty() { return unitIncrement; }
    public final double getUnitIncrement() { return unitIncrement.get(); }
    public final void setUnitIncrement(double v) { unitIncrement.set(v); }
    public final DoubleProperty blockIncrementProperty() { return blockIncrement; }
    public final double getBlockIncrement() { return blockIncrement.get(); }
    public final void setBlockIncrement(double v) { blockIncrement.set(v); }
    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation v) { orientation.set(v); }
}
