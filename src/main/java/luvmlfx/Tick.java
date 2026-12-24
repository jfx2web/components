package luvmlfx;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface Tick extends JSObject {
    void run();
}
