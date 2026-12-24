package luvmlfx;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.JSBody;

/**
 * The content of a drag. Strings and HTML read at once; a drag from outside the page shows its text only when dropped.
 * Files are {@link DroppedFile}s, not java.io.File: a page gets their content, never a path.
 */
public class Dragboard extends Clipboard {
    private final JsTransfer data;

    Dragboard(JsTransfer data) { this.data = data; }

    @Override
    public boolean setContent(ClipboardContent content) {
        if (content.string != null) data.setData("text/plain", content.string);
        if (content.html != null) data.setData("text/html", content.html);
        Drag.content = content;
        return true;
    }

    @Override @SuppressWarnings("deprecation") public boolean hasString() { return has(data, "text/plain"); }
    @Override @SuppressWarnings("deprecation") public String getString() {
        if (!hasString()) return null;
        var s = data.getData("text/plain");
        return s.isEmpty() && Drag.content != null ? Drag.content.string : s;
    }

    public boolean hasHtml() { return has(data, "text/html"); }
    @Override @SuppressWarnings("deprecation") public String getHtml() {
        if (!hasHtml()) return null;
        var s = data.getData("text/html");
        return s.isEmpty() && Drag.content != null ? Drag.content.html : s;
    }

    public boolean hasFiles() { return has(data, "Files"); }

    /** Filled once dropped. */
    public List<DroppedFile> getFiles() {
        var files = new ArrayList<DroppedFile>();
        for (var i = 0; i < count(data); i++) files.add(new DroppedFile(file(data, i)));
        return files;
    }

    @JSBody(params = {"d", "t"}, script = "return Array.from(d.types).includes(t);")
    private static native boolean has(JsTransfer d, String t);

    @JSBody(params = {"d"}, script = "return d.files.length;")
    private static native int count(JsTransfer d);

    @JSBody(params = {"d", "i"}, script = "return d.files[i];")
    private static native JsFile file(JsTransfer d, int i);
}
