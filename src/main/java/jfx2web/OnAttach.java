package jfx2web;

import java.util.function.Consumer;
import luvx.Ref_I;
import org.teavm.jso.JSObject;

/** Hands the live DOM element to a component when its element is rendered. No markup. */
final class OnAttach implements Ref_I<OnAttach> {
    final String name;
    final Consumer<JSObject> action;

    OnAttach(String name, Consumer<JSObject> action) {
        this.name = name;
        this.action = action;
    }

    @Override public void attach(Object liveNode) { action.accept((JSObject) liveNode); }
    @Override public String name() { return name; }
    @Override public OnAttach self() { return this; }
}
