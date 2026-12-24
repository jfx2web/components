package jfx2web;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableNumberValue;
import javafx.beans.value.ObservableValue;

/**
 * JavaFX bindings on luvml elements: {@code span(text(count.asString("Count: %d")))}, {@code button(disabled(count.greaterThan(9)), "+")}.
 * The element follows the observable as a JavaFX control follows its bound property. Used inside the components, and
 * directly in a luvml tree mounted with {@link Live#mount}.
 */
public final class Bind {
    private Bind() {}

    /** The element's text follows the value (it replaces the element's content). */
    public static Binding text(ObservableValue<?> value) {
        return new Binding("text", value, (el, v) -> Dom.text(el, v == null ? "" : String.valueOf(v)));
    }

    public static Binding disabled(ObservableValue<Boolean> value) {
        return new Binding("disabled", value, (el, v) -> Dom.flag(el, "disabled", Boolean.TRUE.equals(v)));
    }

    public static Binding visible(ObservableValue<Boolean> value) {
        return new Binding("visible", value, (el, v) -> Dom.flag(el, "hidden", !Boolean.TRUE.equals(v)));
    }

    /** Any attribute follows the value; null removes it. */
    public static Binding attr(String name, ObservableValue<?> value) {
        return new Binding("attr:" + name, value, (el, v) -> Dom.attr(el, name, v == null ? null : String.valueOf(v)));
    }

    /** One CSS property follows the value: {@code style("gap", px(spacing))}. */
    public static Binding style(String property, ObservableValue<?> value) {
        return new Binding("style:" + property, value, (el, v) -> Dom.style(el, property, v == null ? null : String.valueOf(v)));
    }

    /** As {@link #style}, but a null value leaves the property alone until a value has been written, so it keeps what the element already has. */
    static Binding styleIfSet(String property, ObservableValue<?> value) {
        var wrote = new boolean[1];
        return new Binding("style:" + property, value, (el, v) -> {
            if (v == null && !wrote[0]) return;
            wrote[0] = true;
            Dom.style(el, property, v == null ? null : String.valueOf(v));
        });
    }

    /** An input's value follows the value. The other way, typing, is the input's oninput. */
    public static Binding value(ObservableValue<?> value) {
        return new Binding("value", value, (el, v) -> Dom.value(el, v == null ? "" : String.valueOf(v)));
    }

    public static ObservableValue<String> px(ObservableNumberValue number) {
        return Bindings.createStringBinding(() -> number.doubleValue() + "px", number);
    }
}
