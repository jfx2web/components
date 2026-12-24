package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the frame. */
final class WebDom {
    private WebDom() {}

    @JSBody(params = {"f", "url", "content"}, script = "if (content === null) { f.removeAttribute('srcdoc'); f.src = url; } else { f.removeAttribute('src'); f.srcdoc = content; }")
    static native void navigate(JSObject f, String url, String content);

    /**
     * Before navigating: a closed frame gets an origin of its own, so its scripts run but reach nothing of this page, its
     * storage or its cookies, and cannot send the window elsewhere.
     */
    @JSBody(params = {"f", "closed"}, script = "if (closed) f.setAttribute('sandbox', 'allow-scripts allow-forms allow-modals allow-popups'); else f.removeAttribute('sandbox');")
    static native void close(JSObject f, boolean closed);

    /** Whether the browser reads the address as javascript:, whatever white space hides it. */
    @JSBody(params = {"url"}, script = "try { return new URL(url, document.baseURI).protocol === 'javascript:'; } catch (e) { return false; }")
    static native boolean script(String url);

    /** The title in a text of HTML; nothing of it runs or loads. */
    @JSBody(params = {"html"}, script = "return new DOMParser().parseFromString(html, 'text/html').title || '';")
    static native String titleIn(String html);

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
