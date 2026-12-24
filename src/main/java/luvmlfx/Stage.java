package luvmlfx;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The page as a window: its title is the document's title, and its scene fills it. */
public class Stage {
    private final StringProperty title = new SimpleStringProperty(this, "title");
    private final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    private Scene scene;
    private JSObject host;

    public Stage() { title.addListener((o, was, now) -> { if (isShowing()) title(now); }); }

    public void setScene(Scene value) {
        var shown = isShowing();
        if (shown) close();
        scene = value;
        if (shown) show();
    }

    public void show() {
        if (isShowing() || scene == null) return;
        if (host == null || scene.host != host) {
            if (scene.host == null) {
                var id = newHost(scene.prefWidth, scene.prefHeight);
                scene.show(id);
            }
            host = scene.host;
        }
        attach(host);
        if (getTitle() != null) title(getTitle());
        showing.set(true);
    }

    /** Takes the scene out of the page; {@link #show} puts it back. */
    public void close() {
        if (!isShowing()) return;
        Dom.remove(host);
        showing.set(false);
    }

    public void hide() { close(); }

    @JSBody(params = {"w", "h"}, script = "var d = document.createElement('div'); var n = document.querySelectorAll('.luvmlfx-stage').length; d.id = 'luvmlfx-stage' + n; "
        + "d.className = 'luvmlfx-stage'; d.style.display = 'grid'; d.style.minHeight = h > 0 ? 'max(100vh, ' + h + 'px)' : '100vh'; if (w > 0) d.style.minWidth = w + 'px'; "
        + "document.body.appendChild(d); return d.id;")
    private static native String newHost(double w, double h);

    @JSBody(params = {"el"}, script = "if (!el.isConnected) document.body.appendChild(el);")
    private static native void attach(JSObject el);

    @JSBody(params = {"t"}, script = "document.title = t || '';")
    private static native void title(String t);

    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }
    public final Scene getScene() { return scene; }
    public final ReadOnlyBooleanProperty showingProperty() { return showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return showing.get(); }
}
