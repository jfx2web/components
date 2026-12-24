package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
interface FilesChosen extends JSObject {
    void got(JSObject files);
}
