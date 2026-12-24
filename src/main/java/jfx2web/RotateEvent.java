package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** Two fingers turning around each other. Angles are in degrees, clockwise positive. */
public class RotateEvent extends GestureEvent {
    public static final EventType<RotateEvent> ANY = new EventType<>(Event.ANY, "ROTATE_ANY");
    public static final EventType<RotateEvent> ROTATE = new EventType<>(ANY, "ROTATE");
    public static final EventType<RotateEvent> ROTATION_STARTED = new EventType<>(ANY, "ROTATION_STARTED");
    public static final EventType<RotateEvent> ROTATION_FINISHED = new EventType<>(ANY, "ROTATION_FINISHED");

    static { Gestures.register(ANY, ROTATE, ROTATION_STARTED, ROTATION_FINISHED); }

    private final double angle, total;

    RotateEvent(Handlers h, JSObject el, JsEvent e, EventType<RotateEvent> type, double angle, double total) {
        super(h, el, e, type, true);
        this.angle = angle;
        this.total = total;
    }

    public final double getAngle() { return angle; }
    public final double getTotalAngle() { return total; }
}
