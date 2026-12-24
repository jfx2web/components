package jfx2web;

import java.util.function.Consumer;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * The system clipboard, as far as a page may use it: it can be written (from a user's action, on https or localhost), and
 * it can only be read asynchronously, with {@link #readString} and {@link #readHtml}: the browser may ask the user first.
 */
public class Clipboard {
    private static final Clipboard SYSTEM = new Clipboard();

    Clipboard() { }

    public static Clipboard getSystemClipboard() { return SYSTEM; }

    /** False when the browser offers no clipboard to this page. */
    public boolean setContent(ClipboardContent content) { return write(content.string, content.html); }

    /** @deprecated a page cannot read the clipboard at once: {@link #readString}. A {@link Dragboard} can. */
    @Deprecated public String getString() { throw async(); }
    /** @deprecated a page cannot read the clipboard at once: {@link #readHtml}. */
    @Deprecated public String getHtml() { throw async(); }
    /** @deprecated a page cannot look into the clipboard at once. */
    @Deprecated public boolean hasString() { throw async(); }

    private static UnsupportedOperationException async() {
        return new UnsupportedOperationException("the browser reads the clipboard only asynchronously: use readString or readHtml");
    }

    /** Null is given when the clipboard holds no such text; {@code refused} when the browser does not allow reading. */
    public void readString(Consumer<String> done, Consumer<String> refused) { read("text/plain", done::accept, refused::accept); }
    public void readHtml(Consumer<String> done, Consumer<String> refused) { read("text/html", done::accept, refused::accept); }

    @JSFunctor
    private interface Text extends JSObject {
        void accept(String text);
    }

    @JSBody(params = {"s", "h"}, script = "if (!navigator.clipboard) return false; if (h === null) { navigator.clipboard.writeText(s || ''); return true; } "
        + "var parts = {'text/html': new Blob([h], {type: 'text/html'})}; if (s !== null) parts['text/plain'] = new Blob([s], {type: 'text/plain'}); "
        + "navigator.clipboard.write([new ClipboardItem(parts)]); return true;")
    private static native boolean write(String s, String h);

    @JSBody(params = {"type", "done", "refused"}, script = "if (!navigator.clipboard) { refused('no clipboard'); return; } "
        + "navigator.clipboard.read().then(function (items) { var i = items.find(function (x) { return x.types.includes(type); }); "
        + "if (!i) done(null); else i.getType(type).then(function (b) { return b.text(); }).then(done); }, function (failure) { refused(String(failure.message || failure)); });")
    private static native void read(String type, Text done, Text refused);
}
