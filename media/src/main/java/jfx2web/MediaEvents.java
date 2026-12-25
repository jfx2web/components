package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
public interface MediaEvents extends JSObject {
    void on(String name, String detail);
}
