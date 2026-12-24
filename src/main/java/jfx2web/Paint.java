package jfx2web;

import org.teavm.jso.JSObject;

/** What a shape or a canvas is painted with: a Color, a LinearGradient or a RadialGradient. */
public abstract class Paint {
    protected Paint() {}

    public abstract boolean isOpaque();

    /** The value of fill or stroke inside this svg element; a gradient adds its definition to it. */
    public abstract String svg(JSObject svg);

    /** The canvas fillStyle or strokeStyle for something with these bounds. */
    public abstract Object canvas(JSObject context, double x, double y, double width, double height);

    public static Paint valueOf(String value) { return Color.web(value); }
}
