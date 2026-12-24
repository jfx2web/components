package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface TextRead extends JSObject {
    void got(String text);
}
