package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.ArrayBuffer;

@JSFunctor
interface BufferRead extends JSObject {
    void got(ArrayBuffer buffer);
}
