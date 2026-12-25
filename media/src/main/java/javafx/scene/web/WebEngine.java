package javafx.scene.web;

import jfx2web.LoadWorker;
import jfx2web.WebDom;
import jfx2web.WorkerState;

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
 * <p>{@link #loadContent} shows HTML from anywhere: its scripts run, but in an origin of their own, away from this page, its
 * storage and its cookies, and {@link #executeScript} throws. {@link #loadTrustedContent}, which JavaFX does not have, runs
 * HTML of the app's own with all rights of this page, open to executeScript.
 */
public final class WebEngine {
    static final String CLOSED = "loadContent shows its HTML closed off from this page: executeScript needs loadTrustedContent";
    static final String BLOCKED = "the page is from another origin: the browser does not let its title, location or scripts be read";

    final ReadOnlyStringWrapper location = new ReadOnlyStringWrapper(this, "location", "");
    final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper(this, "title");
    final ReadOnlyBooleanWrapper crossOrigin = new ReadOnlyBooleanWrapper(this, "crossOrigin");
    final ObjectProperty<EventHandler<WebErrorEvent>> onError = new SimpleObjectProperty<>(this, "onError");
    private final LoadWorker worker = new LoadWorker();
    private JSObject frame;
    private String url, content;
    private boolean trusted;

    WebEngine() { }

    public void load(String address) {
        if (address != null && WebDom.script(address)) throw new IllegalArgumentException("a javascript: address would run with this page's rights: use executeScript");
        trusted = false;
        request(address == null || address.isEmpty() ? "about:blank" : address, null, address == null ? "" : address);
    }

    public void loadContent(String html) { content(html, false); }

    /** Web only: HTML of the app's own, with all rights of this page. Never for text that came from anywhere else. */
    public void web_loadTrustedContent(String html) { content(html, true); }

    private void content(String html, boolean own) {
        trusted = own;
        request(null, html == null ? "" : html, "");
    }

    private boolean closed() { return content != null && !trusted; }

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
        WebDom.close(frame, closed());
        WebDom.navigate(frame, url, content);
    }

    void web_attach(JSObject element) {
        if (frame != null) return;
        frame = element;
        WebDom.onLoad(frame, this::loaded);
        if (url != null || content != null) navigate();
    }

    private void loaded() {
        // the empty page a new frame starts with is not one that was asked for
        if ((url == null && content == null) || WebDom.starting(frame, url, content)) return;
        var readable = WebDom.readable(frame);
        crossOrigin.set(!readable && !closed());
        if (closed()) {
            var name = WebDom.titleIn(content);
            title.set(name.isEmpty() ? null : name);
        } else if (readable) {
            var at = WebDom.location(frame);
            if (content == null) location.set(at);
            var name = WebDom.title(frame);
            title.set(name.isEmpty() ? null : name);
        }
        worker.state.set(WorkerState.SUCCEEDED);
        var handler = onError.get();
        if (web_isCrossOrigin() && handler != null) handler.handle(new WebErrorEvent(BLOCKED));
    }

    /** Runs a script in the shown page, for a page of this origin only: strings, numbers and booleans come back as Java's. */
    public Object executeScript(String script) {
        if (frame == null) throw new IllegalStateException("the WebView is not shown yet");
        if (closed()) throw new SecurityException(CLOSED);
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
    public ReadOnlyBooleanProperty web_crossOriginProperty() { return crossOrigin.getReadOnlyProperty(); }
    public boolean web_isCrossOrigin() { return crossOrigin.get(); }
    public ObjectProperty<EventHandler<WebErrorEvent>> onErrorProperty() { return onError; }
    public EventHandler<WebErrorEvent> getOnError() { return onError.get(); }
    public void setOnError(EventHandler<WebErrorEvent> value) { onError.set(value); }
}
