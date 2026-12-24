package luvmlfx;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** A JavaScript event listener written in Java. */
@JSFunctor
interface PopupListener extends JSObject {
    void on(JSObject event);
}
