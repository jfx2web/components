package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** A JavaScript event listener written in Java. */
@JSFunctor
public interface PopupListener extends JSObject {
    void on(JSObject event);
}
