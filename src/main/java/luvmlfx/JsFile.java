package luvmlfx;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

interface JsFile extends JSObject {
    @JSProperty String getName();
    @JSProperty double getSize();
    @JSProperty String getType();
}
