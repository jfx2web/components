package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** Drawing and measuring for a component that makes elements itself: html and svg elements by name, text widths, sizes. */
public final class Gfx {
    private Gfx() {}

    @JSFunctor
    public interface Done extends JSObject {
        void run();
    }

    @JSBody(params = {"parent", "tag"}, script = "var made = document.createElement(tag); if (parent) parent.appendChild(made); return made;")
    public static native JSObject html(JSObject parent, String tag);

    @JSBody(params = {"parent", "tag"}, script = "var made = document.createElementNS('http://www.w3.org/2000/svg', tag); if (parent) parent.appendChild(made); return made;")
    public static native JSObject svg(JSObject parent, String tag);

    @JSBody(params = {"el", "n", "v"}, script = "el.setAttribute(n, v);")
    public static native void set(JSObject el, String n, String v);

    @JSBody(params = {"el", "n", "v"}, script = "el.setAttribute(n, v);")
    public static native void set(JSObject el, String n, double v);

    /** Adds declarations to the element's own style. */
    @JSBody(params = {"el", "css"}, script = "el.style.cssText += ';' + css;")
    public static native void css(JSObject el, String css);

    @JSBody(params = {"el", "n"}, script = "return el.getAttribute(n);")
    public static native String get(JSObject el, String n);

    @JSBody(params = {"el", "t"}, script = "el.textContent = t;")
    public static native void content(JSObject el, String t);

    /** Width of one line of text in a CSS font. */
    @JSBody(params = {"text", "font"}, script = "var ruler = window.__luvMeasure || (window.__luvMeasure = document.createElement('canvas').getContext('2d')); "
        + "ruler.font = font; return ruler.measureText(text).width;")
    public static native double textWidth(String text, String font);

    /** x, y, width, height of an svg element's geometry, measured off the page. */
    @JSBody(params = {"el"}, script = "var stage = document.createElementNS('http://www.w3.org/2000/svg', 'svg'); stage.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden'; "
        + "var copy = el.cloneNode(true); stage.appendChild(copy); document.body.appendChild(stage); var area = copy.getBBox(); stage.remove(); return [area.x, area.y, area.width, area.height];")
    public static native double[] bounds(JSObject el);

    /** Calls back now and whenever the element's size changes. */
    @JSBody(params = {"el", "changed"}, script = "new ResizeObserver(function () { changed(); }).observe(el);")
    public static native void observe(JSObject el, Done changed);

    @JSBody(params = {"run"}, script = "queueMicrotask(function () { run(); });")
    public static native void later(Done run);

    @JSBody(params = {"el"}, script = "return el.offsetWidth;")
    public static native double width(JSObject el);

    @JSBody(params = {"el"}, script = "return el.offsetHeight;")
    public static native double height(JSObject el);

    @JSBody(params = {"svg", "x", "y", "width", "height"}, script = "svg.setAttribute('viewBox', x + ' ' + y + ' ' + width + ' ' + height);")
    public static native void viewBox(JSObject svg, double x, double y, double width, double height);

    /** A number to three places. Java's own rounding and writing of numbers is slow in a browser: it has no 64 bit integers. */
    @JSBody(params = "value", script = "return String(Math.round(value * 1000) / 1000);")
    public static native String thousandths(double value);
}
