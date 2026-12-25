package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.Int8Array;

/** The crossings into JavaScript of the file dialogs. */
public final class FileDom {
    private FileDom() {}

    /** Opens the browser's dialog; done gets the files, or null when cancelled. Throws without a user's click or key press, where a browser would do nothing. */
    public static void choose(boolean multiple, boolean directory, String accept, FilesChosen done) {
        if (!active()) throw new IllegalStateException("a file dialog opens only from the user's click or key press");
        open(multiple, directory, accept, done);
    }

    @JSBody(script = "return !navigator.userActivation || navigator.userActivation.isActive;")
    private static native boolean active();

    @JSBody(params = {"multiple", "directory", "accept", "done"}, script = "var i = document.createElement('input'); i.type = 'file'; i.hidden = true; i.className = 'fx-file-chooser'; "
        + "i.multiple = multiple; i.webkitdirectory = directory; if (accept) i.accept = accept; "
        + "i.addEventListener('change', function () { i.remove(); done(Array.from(i.files)); }); "
        + "i.addEventListener('cancel', function () { i.remove(); done(null); }); document.body.appendChild(i); i.click();")
    private static native void open(boolean multiple, boolean directory, String accept, FilesChosen done);

    @JSBody(params = {"a"}, script = "return a ? a.length : 0;")
    public static native int length(JSObject a);

    @JSBody(params = {"a", "i"}, script = "return a[i];")
    public static native JSObject at(JSObject a, int i);

    @JSBody(params = {"f"}, script = "return f.name;")
    static native String name(JSObject f);

    @JSBody(params = {"f"}, script = "return f.webkitRelativePath || f.name;")
    static native String path(JSObject f);

    @JSBody(params = {"f"}, script = "return f.size;")
    static native double size(JSObject f);

    @JSBody(params = {"f"}, script = "return f.lastModified;")
    static native double modified(JSObject f);

    @JSBody(params = {"f", "done", "failed"}, script = "f.text().then(function (found) { done(found); }, function (failure) { failed(String(failure)); });")
    static native void text(JSObject f, TextRead done, TextRead failed);

    @JSBody(params = {"f", "done", "failed"}, script = "f.arrayBuffer().then(function (found) { done(found); }, function (failure) { failed(String(failure)); });")
    static native void buffer(JSObject f, BufferRead done, TextRead failed);

    @JSBody(params = {"t"}, script = "return new Blob([t], {type: 'text/plain;charset=utf-8'});")
    public static native JSObject blob(String t);

    @JSBody(params = {"b"}, script = "return new Blob([b], {type: 'application/octet-stream'});")
    public static native JSObject blob(Int8Array b);

    @JSBody(params = {"name", "blob"}, script = "var a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = name; document.body.appendChild(a); a.click(); a.remove(); "
        + "setTimeout(function () { URL.revokeObjectURL(a.href); }, 60000);")
    public static native void download(String name, JSObject blob);
}
