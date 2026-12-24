package jfx2web;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

/** A drag's DataTransfer. */
interface JsTransfer extends JSObject {
    String getData(String type);
    void setData(String type, String value);
    @JSProperty String getDropEffect();
    @JSProperty void setDropEffect(String effect);
    @JSProperty String getEffectAllowed();
    @JSProperty void setEffectAllowed(String effect);
}
