package jfx2web;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.teavm.jso.JSObject;
import org.teavm.jso.typedarrays.Int8Array;

/** A file the user chose, in place of java.io.File: its content is read with a callback. */
public final class ChosenFile {
    private final JSObject file;

    public ChosenFile(JSObject file) { this.file = file; }

    public static List<ChosenFile> all(JSObject files) {
        var list = new ArrayList<ChosenFile>();
        for (var i = 0; i < FileDom.length(files); i++) list.add(new ChosenFile(FileDom.at(files, i)));
        return List.copyOf(list);
    }

    public String getName() { return FileDom.name(file); }
    /** The path from the chosen folder, or the name. */
    public String getPath() { return FileDom.path(file); }
    public long length() { return (long) FileDom.size(file); }
    public long lastModified() { return (long) FileDom.modified(file); }

    /** The content as UTF-8 text. */
    public void readText(Consumer<String> done, Consumer<String> failed) { FileDom.text(file, done::accept, failed::accept); }

    public void readBytes(Consumer<byte[]> done, Consumer<String> failed) {
        FileDom.buffer(file, buffer -> done.accept(new Int8Array(buffer).copyToJavaArray()), failed::accept);
    }

    @Override public String toString() { return getPath(); }
}
