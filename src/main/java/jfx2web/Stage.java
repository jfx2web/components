package jfx2web;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * JavaFX's Stage. The one {@link Application#start} is given is the page: its title is the document's, its scene fills
 * it. A further stage is a window inside the page, since a browser page has one window. There is no showAndWait: a
 * browser cannot block.
 */
public class Stage extends StageState {
    private static int windows;
    private final boolean page;
    private JSObject host, box;

    public Stage() { this(StageStyle.DECORATED); }

    public Stage(StageStyle style) {
        super(style);
        page = false;
        follow();
    }

    private Stage(boolean page) {
        super(StageStyle.DECORATED);
        this.page = page;
        follow();
    }

    static Stage ofPage() { return new Stage(true); }

    private void follow() {
        title.addListener((o, was, now) -> { if (isShowing()) showTitle(); });
        x.addListener(o -> place());
        y.addListener(o -> place());
        width.addListener(o -> size());
        height.addListener(o -> size());
        iconified.addListener((o, was, now) -> { if (box != null) StageWindow.roll(box, now, decorated()); });
        resizable.addListener((o, was, now) -> { if (box != null) StageWindow.resizable(box, now && decorated()); });
        opacity.addListener(o -> fade());
        fullScreen.addListener((o, was, now) -> {
            var target = page ? Js.documentElement() : box;
            if (target != null && StageWindow.isFull(target) != now) StageWindow.fullScreen(target, now);
        });
        icons.addListener((ListChangeListener<Image>) c -> showIcon());
    }

    public void setScene(Scene value) {
        var shown = isShowing();
        if (shown) takeOut();
        scene = value;
        showing.set(false);
        if (shown) show();
    }

    public void show() {
        if (isShowing() || scene == null) return;
        if (page) showPage();
        else showWindow();
        showTitle();
        showIcon();
        // asked for before there was a window
        if (box != null && fullScreen.get() && !StageWindow.isFull(box)) StageWindow.fullScreen(box, true);
        showing.set(true);
        send(onShown, WindowEvent.WINDOW_SHOWN);
    }

    private void showPage() {
        if (host == null || scene.host != host) {
            if (scene.host == null) scene.show(newHost(scene.prefWidth, scene.prefHeight));
            host = scene.host;
        }
        attach(host);
    }

    private void showWindow() {
        if (box == null) {
            box = StageWindow.create(decorated(), style == StageStyle.TRANSPARENT, this::requestClose);
            StageWindow.resizable(box, isResizable() && decorated());
            var shown = box;
            StageWindow.onFullScreenChange(box, () -> {
                var full = StageWindow.isFull(shown);
                StageWindow.fill(shown, full);
                fullScreen.set(full);
            });
        }
        StageWindow.open(box, modality != Modality.NONE);
        if (scene.host == null) {
            var id = "jfx2web-window" + windows++;
            StageWindow.host(box, id);
            if (scene.prefWidth > 0 && scene.prefHeight > 0) StageWindow.size(box, scene.prefWidth, -1);
            scene.show(id);
            Scenes.size(scene.host, scene.prefWidth, scene.prefHeight);
        } else StageWindow.adopt(box, scene.host);
        host = scene.host;
        place();
        size();
        fade();
    }

    private void takeOut() {
        if (box != null) StageWindow.remove(box);
        if (page && host != null) Dom.remove(host);
    }

    /** Takes the window, or the page's scene, out of the page; {@link #show} puts it back. */
    public void close() {
        if (!isShowing()) return;
        send(onHiding, WindowEvent.WINDOW_HIDING);
        takeOut();
        showing.set(false);
        send(onHidden, WindowEvent.WINDOW_HIDDEN);
    }

    public void hide() { close(); }

    private void requestClose() {
        var event = send(onCloseRequest, WindowEvent.WINDOW_CLOSE_REQUEST);
        if (!event.isConsumed()) close();
    }

    private WindowEvent send(EventHandler<WindowEvent> handler, javafx.event.EventType<WindowEvent> type) {
        var event = new WindowEvent(type);
        if (handler != null) handler.handle(event);
        return event;
    }

    private void showTitle() {
        var text = getTitle();
        if (box != null) StageWindow.title(box, text);
        else if (page && text != null) documentTitle(text);
    }

    private void showIcon() { if (page && !icons.isEmpty()) StageWindow.icon(icons.get(0).getUrl()); }
    private void fade() { if (box != null) StageWindow.opacity(box, opacity.get()); }
    private void place() { if (box != null && !(Double.isNaN(x.get()) && Double.isNaN(y.get()))) StageWindow.move(box, x.get(), y.get()); }
    private void size() { if (box != null) StageWindow.size(box, width.get(), height.get()); }

    public void centerOnScreen() { if (box != null) StageWindow.center(box); }
    public void toFront() { if (box != null && isShowing()) StageWindow.open(box, modality != Modality.NONE); }
    /** The window takes the size its scene asks for again. */
    public void sizeToScene() { if (box != null) StageWindow.size(box, -1, -1); }

    public final double getX() { return box != null && isShowing() ? StageWindow.measure(box, "left") : x.get(); }
    public final double getY() { return box != null && isShowing() ? StageWindow.measure(box, "top") : y.get(); }
    public final double getWidth() { return !isShowing() ? width.get() : StageWindow.measure(box != null ? box : host, "width"); }
    public final double getHeight() { return !isShowing() ? height.get() : StageWindow.measure(box != null ? box : host, "height"); }

    @JSBody(params = {"w", "h"}, script = "var d = document.createElement('div'); var n = document.querySelectorAll('.jfx2web-stage').length; d.id = 'jfx2web-stage' + n; "
        + "d.className = 'jfx2web-stage'; d.style.display = 'grid'; d.style.minHeight = h > 0 ? 'max(100vh, ' + h + 'px)' : '100vh'; if (w > 0) d.style.minWidth = w + 'px'; "
        + "document.body.appendChild(d); return d.id;")
    private static native String newHost(double w, double h);

    @JSBody(params = {"el"}, script = "if (!el.isConnected) document.body.appendChild(el);")
    private static native void attach(JSObject el);

    @JSBody(params = {"t"}, script = "document.title = t;")
    private static native void documentTitle(String t);
}
