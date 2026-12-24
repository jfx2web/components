package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface Fraction extends JSObject {
    void at(double fraction);
}
