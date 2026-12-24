package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** Two fingers moving apart or together, or a touchpad pinch. */
public class ZoomEvent extends GestureEvent {
    public static final EventType<ZoomEvent> ANY = new EventType<>(Event.ANY, "ZOOM_ANY");
    public static final EventType<ZoomEvent> ZOOM = new EventType<>(ANY, "ZOOM");
    public static final EventType<ZoomEvent> ZOOM_STARTED = new EventType<>(ANY, "ZOOM_STARTED");
    public static final EventType<ZoomEvent> ZOOM_FINISHED = new EventType<>(ANY, "ZOOM_FINISHED");

    static { Gestures.register(ANY, ZOOM, ZOOM_STARTED, ZOOM_FINISHED); }

    private final double factor, total;

    ZoomEvent(Handlers h, JSObject el, JsEvent e, EventType<ZoomEvent> type, double factor, double total, boolean direct) {
        super(h, el, e, type, direct);
        this.factor = factor;
        this.total = total;
    }

    public final double getZoomFactor() { return factor; }
    public final double getTotalZoomFactor() { return total; }
}
