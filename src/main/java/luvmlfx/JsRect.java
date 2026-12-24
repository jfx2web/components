package luvmlfx;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

interface JsRect extends JSObject {
    @JSProperty double getX();
    @JSProperty double getY();
    @JSProperty double getWidth();
    @JSProperty double getHeight();
}
