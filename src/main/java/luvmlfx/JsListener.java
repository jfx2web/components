package luvmlfx;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface JsListener extends JSObject {
    void handle(JsEvent e);
}
