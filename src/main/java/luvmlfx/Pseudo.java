package luvmlfx;

import javafx.beans.value.ObservableValue;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** A JavaFX pseudo-class the browser lacks, as a word in the element's data-fx attribute: {@code [data-fx~="selected"]}. */
final class Pseudo {
    private Pseudo() {}

    static Binding of(String state, ObservableValue<Boolean> on) {
        return new Binding("fx:" + state, on, (el, v) -> word(el, state, Boolean.TRUE.equals(v)));
    }

    @JSBody(params = {"el", "w", "on"}, script = "var s = (el.getAttribute('data-fx') || '').split(' ').filter(function (x) { return x && x !== w; });"
        + "if (on) s.push(w); if (s.length) el.setAttribute('data-fx', s.join(' ')); else el.removeAttribute('data-fx');")
    private static native void word(JSObject el, String w, boolean on);
}
