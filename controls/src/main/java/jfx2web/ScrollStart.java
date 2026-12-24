package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** Where the thumb stood when a drag began, as a share of the range. */
@JSFunctor
interface ScrollStart extends JSObject {
    double at();
}
