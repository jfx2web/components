package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the frame. */
final class WebDom {
    private WebDom() {}

    @JSBody(params = {"f", "url", "content"}, script = "if (content === null) { f.removeAttribute('srcdoc'); f.src = url; } else { f.removeAttribute('src'); f.srcdoc = content; }")
    static native void navigate(JSObject f, String url, String content);

    @JSBody(params = {"f", "done"}, script = "f.addEventListener('load', function () { done(); });")
    static native void onLoad(JSObject f, Tick done);

    /** A load event of the initial empty page, told while another address is on its way. */
    @JSBody(params = {"f", "url", "content"}, script = "try { var at = f.contentWindow.location.href; return at === 'about:blank' && (content !== null || url !== 'about:blank'); } catch (e) { return false; }")
    static native boolean starting(JSObject f, String url, String content);

    @JSBody(params = {"f"}, script = "try { return !!(f.contentDocument && f.contentWindow.location.href); } catch (e) { return false; }")
    static native boolean readable(JSObject f);

    @JSBody(params = {"f"}, script = "return f.contentWindow.location.href;")
    static native String location(JSObject f);

    @JSBody(params = {"f"}, script = "return f.contentDocument.title || '';")
    static native String title(JSObject f);

    @JSBody(params = {"f", "s"}, script = "return { v: f.contentWindow.eval(s) };")
    static native JSObject eval(JSObject f, String s);

    @JSBody(params = {"r"}, script = "return r.v === null || r.v === undefined ? 'u' : typeof r.v;")
    static native String kind(JSObject r);

    @JSBody(params = {"r"}, script = "return r.v;")
    static native String string(JSObject r);

    @JSBody(params = {"r"}, script = "return r.v;")
    static native boolean bool(JSObject r);

    @JSBody(params = {"r"}, script = "return r.v;")
    static native double number(JSObject r);

    @JSBody(params = {"r"}, script = "return r.v;")
    static native JSObject object(JSObject r);
}
