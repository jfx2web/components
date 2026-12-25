package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** The part of a scroll bar a press landed on. */
@JSFunctor
public interface ScrollPart extends JSObject {
    void pressed(String part);
}
