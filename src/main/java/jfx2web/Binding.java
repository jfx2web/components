package jfx2web;

import java.util.function.BiConsumer;
import javafx.beans.value.ObservableValue;
import luvx.Ref_I;
import org.teavm.jso.JSObject;

/** One JavaFX observable bound to one thing on an element: written when the element is rendered, and again on every change. No markup. */
public final class Binding implements Ref_I<Binding> {
    final String name;
    final ObservableValue<?> value;
    final BiConsumer<JSObject, Object> write;

    Binding(String name, ObservableValue<?> value, BiConsumer<JSObject, Object> write) {
        this.name = name;
        this.value = value;
        this.write = write;
    }

    @Override
    public void attach(Object liveNode) {
        var el = (JSObject) liveNode;
        write.accept(el, value.getValue());
        if (Dom.bound(el, name)) return;
        Dom.markBound(el, name);
        value.addListener((o, was, now) -> write.accept(el, now));
    }

    @Override public String name() { return name; }
    @Override public Binding self() { return this; }
    @Override public String toString() { return name + "=<bound>"; }
}
