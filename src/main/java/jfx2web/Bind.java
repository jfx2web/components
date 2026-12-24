package jfx2web;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableNumberValue;
import javafx.beans.value.ObservableValue;
import luvx.Ref_I;
import org.teavm.jso.JSObject;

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

    /** A boolean property of the element itself, such as an input's {@code checked}. */
    public static Binding flag(String property, ObservableValue<Boolean> value) {
        return new Binding(property, value, (el, v) -> Dom.flag(el, property, Boolean.TRUE.equals(v)));
    }

    /**
     * A pseudo-class of the component, on while the value is true: {@code pseudoClass("full", full)} is {@code .rating:full} in
     * a style rule. On the element it is a word of an attribute, {@code data-fx="full"}, which plain CSS matches with
     * {@code [data-fx~="full"]}.
     */
    public static Binding pseudoClass(String name, ObservableValue<Boolean> on) {
        return new Binding("fx:" + name, on, (el, v) -> Dom.word(el, "data-fx", name, Boolean.TRUE.equals(v)));
    }

    /** Whatever the others do not cover: {@code write} runs with the element when it is made and on every change. The name is unique on its element. */
    @SuppressWarnings("unchecked")
    public static <T> Binding to(String name, ObservableValue<T> value, BiConsumer<JSObject, T> write) {
        return new Binding(name, value, (el, v) -> write.accept(el, (T) v));
    }

    /** Hands over the live element it stands in, once it is made: {@code input(element("box", el -> box = el))}. For a node's outermost element there is {@link NodeBase#whenShown}. */
    public static Ref_I<?> element(String name, Consumer<JSObject> action) { return new OnAttach(name, action); }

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
