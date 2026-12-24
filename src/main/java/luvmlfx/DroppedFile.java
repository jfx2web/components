package luvmlfx;

import java.util.function.Consumer;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** A file dropped on the page: its name, size and MIME type, and its text, read asynchronously. */
public final class DroppedFile {
    private final JsFile file;

    DroppedFile(JsFile file) { this.file = file; }

    public String getName() { return file.getName(); }
    public long length() { return (long) file.getSize(); }
    public String getType() { return file.getType(); }

    public void readString(Consumer<String> done) { read(file, done::accept); }

    @JSFunctor
    private interface Text extends JSObject {
        void accept(String text);
    }

    @JSBody(params = {"f", "done"}, script = "f.text().then(done);")
    private static native void read(JsFile f, Text done);
}
