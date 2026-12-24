package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface SpectrumTold extends JSObject {
    void on(double time, float[] loud);
}
