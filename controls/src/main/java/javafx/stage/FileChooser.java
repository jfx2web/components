package javafx.stage;

import jfx2web.ChosenFile;
import jfx2web.FileDom;

import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * JavaFX's FileChooser in a browser. A page cannot wait for a dialog, so the answer comes to a callback: null when the
 * user cancelled. A dialog opens only from a click or key press. All filters are offered together, and the user may still
 * pick other files. There is no save dialog: {@link #save} downloads under {@link #setInitialFileName}. The browser takes
 * no title or folder to start in.
 */
public final class FileChooser {
    /** {@code new ExtensionFilter("Text files", "*.txt", "*.md")}. */
    public static final class ExtensionFilter {
        private final String description;
        private final List<String> extensions;

        public ExtensionFilter(String description, String... extensions) { this(description, List.of(extensions)); }

        public ExtensionFilter(String description, List<String> extensions) {
            this.description = description;
            this.extensions = List.copyOf(extensions);
        }

        public String getDescription() { return description; }
        public List<String> getExtensions() { return extensions; }
    }

    final StringProperty initialFileName = new SimpleStringProperty(this, "initialFileName");
    private final ObservableList<ExtensionFilter> filters = FXCollections.observableArrayList();

    public void showOpenDialog(Consumer<ChosenFile> done) {
        FileDom.choose(false, false, accept(), files -> done.accept(FileDom.length(files) == 0 ? null : new ChosenFile(FileDom.at(files, 0))));
    }

    public void showOpenMultipleDialog(Consumer<List<ChosenFile>> done) {
        FileDom.choose(true, false, accept(), files -> done.accept(FileDom.length(files) == 0 ? null : ChosenFile.all(files)));
    }

    public void web_save(String text) { FileDom.download(name(), FileDom.blob(text)); }

    public void web_save(byte[] bytes) { FileDom.download(name(), FileDom.blob(org.teavm.jso.typedarrays.Int8Array.copyFromJavaArray(bytes))); }

    private String name() { return getInitialFileName() == null ? "download" : getInitialFileName(); }

    /** The accept attribute; empty, for any file, when a filter takes any. */
    private String accept() {
        var all = new StringBuilder();
        for (var filter : filters) for (var extension : filter.getExtensions()) {
            if (extension.equals("*.*") || extension.equals("*")) return "";
            if (!all.isEmpty()) all.append(',');
            all.append(extension.startsWith("*") ? extension.substring(1) : extension);
        }
        return all.toString();
    }

    public ObservableList<ExtensionFilter> getExtensionFilters() { return filters; }
    public StringProperty initialFileNameProperty() { return initialFileName; }
    public String getInitialFileName() { return initialFileName.get(); }
    public void setInitialFileName(String value) { initialFileName.set(value); }
}
