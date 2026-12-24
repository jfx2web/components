package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.EventHandler;
import org.teavm.jso.JSObject;

/**
 * JavaFX's WebEngine over an iframe. A page from another origin is shown, but its title, the links followed inside it and
 * its scripts are closed to this page: title is null, location stays what was asked for, {@link #crossOriginProperty} is
 * true, onError is told, and {@link #executeScript} throws. The browser does not report a page that failed to load or
 * refused to be framed: it looks like one from another origin.
 *
 * <p>{@link #loadContent} runs the given HTML with this page's own origin, scripts included: give it only HTML you trust.
 */
public final class WebEngine {
    static final String BLOCKED = "the page is from another origin: the browser does not let its title, location or scripts be read";

    final ReadOnlyStringWrapper location = new ReadOnlyStringWrapper(this, "location", "");
    final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper(this, "title");
    final ReadOnlyBooleanWrapper crossOrigin = new ReadOnlyBooleanWrapper(this, "crossOrigin");
    final ObjectProperty<EventHandler<WebErrorEvent>> onError = new SimpleObjectProperty<>(this, "onError");
    private final LoadWorker worker = new LoadWorker();
    private JSObject frame;
    private String url, content;

    WebEngine() { }

    public void load(String address) { request(address == null || address.isEmpty() ? "about:blank" : address, null, address == null ? "" : address); }

    public void loadContent(String html) { request(null, html == null ? "" : html, ""); }

    /** text/html, application/xhtml+xml or text/plain. */
    public void loadContent(String text, String contentType) {
        if (contentType.equals("text/html") || contentType.equals("application/xhtml+xml")) loadContent(text);
        else if (contentType.equals("text/plain")) loadContent("<pre>" + text.replace("&", "&amp;").replace("<", "&lt;") + "</pre>");
        else throw new IllegalArgumentException("loadContent cannot show " + contentType + " in a browser frame");
    }

    public void reload() { if (url != null || content != null) start(); }

    private void request(String address, String html, String shown) {
        url = address;
        content = html;
        location.set(shown);
        start();
    }

    private void start() {
        title.set(null);
        crossOrigin.set(false);
        worker.state.set(WorkerState.SCHEDULED);
        if (frame != null) navigate();
    }

    private void navigate() {
        worker.state.set(WorkerState.RUNNING);
        WebDom.navigate(frame, url, content);
    }

    void attach(JSObject element) {
        if (frame != null) return;
        frame = element;
        WebDom.onLoad(frame, this::loaded);
        if (url != null || content != null) navigate();
    }

    private void loaded() {
        // the empty page a new frame starts with is not one that was asked for
        if ((url == null && content == null) || WebDom.starting(frame, url, content)) return;
        var readable = WebDom.readable(frame);
        crossOrigin.set(!readable);
        if (readable) {
            var at = WebDom.location(frame);
            if (content == null) location.set(at);
            var name = WebDom.title(frame);
            title.set(name.isEmpty() ? null : name);
        }
        worker.state.set(WorkerState.SUCCEEDED);
        var handler = onError.get();
        if (!readable && handler != null) handler.handle(new WebErrorEvent(BLOCKED));
    }

    /** Runs a script in the shown page, for a page of this origin only: strings, numbers and booleans come back as Java's. */
    public Object executeScript(String script) {
        if (frame == null) throw new IllegalStateException("the WebView is not shown yet");
        if (!WebDom.readable(frame)) throw new SecurityException(BLOCKED);
        var result = WebDom.eval(frame, script);
        return switch (WebDom.kind(result)) {
            case "string" -> WebDom.string(result);
            case "boolean" -> WebDom.bool(result);
            case "number" -> number(WebDom.number(result));
            case "u" -> null;
            default -> WebDom.object(result);
        };
    }

    private static Object number(double v) { return v == (int) v ? (Object) (int) v : (Object) v; }

    public LoadWorker getLoadWorker() { return worker; }
    public ReadOnlyStringProperty locationProperty() { return location.getReadOnlyProperty(); }
    public String getLocation() { return location.get(); }
    public ReadOnlyStringProperty titleProperty() { return title.getReadOnlyProperty(); }
    public String getTitle() { return title.get(); }
    public ReadOnlyBooleanProperty crossOriginProperty() { return crossOrigin.getReadOnlyProperty(); }
    public boolean isCrossOrigin() { return crossOrigin.get(); }
    public ObjectProperty<EventHandler<WebErrorEvent>> onErrorProperty() { return onError; }
    public EventHandler<WebErrorEvent> getOnError() { return onError.get(); }
    public void setOnError(EventHandler<WebErrorEvent> value) { onError.set(value); }
}
