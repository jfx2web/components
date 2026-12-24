package jfx2web;

import java.util.List;
import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A finger touching the screen: each event is about one point, and lists all of them. */
public class TouchEvent extends InputEvent {
    public static final EventType<TouchEvent> ANY = new EventType<>(Event.ANY, "TOUCH");
    public static final EventType<TouchEvent> TOUCH_PRESSED = new EventType<>(ANY, "TOUCH_PRESSED");
    public static final EventType<TouchEvent> TOUCH_MOVED = new EventType<>(ANY, "TOUCH_MOVED");
    public static final EventType<TouchEvent> TOUCH_RELEASED = new EventType<>(ANY, "TOUCH_RELEASED");
    public static final EventType<TouchEvent> TOUCH_STATIONARY = new EventType<>(ANY, "TOUCH_STATIONARY");

    static { Gestures.register(ANY, TOUCH_PRESSED, TOUCH_MOVED, TOUCH_RELEASED, TOUCH_STATIONARY); }

    private final TouchPoint point;
    private final List<TouchPoint> points;

    TouchEvent(Handlers h, JsEvent e, EventType<TouchEvent> type, TouchPoint point, List<TouchPoint> points) {
        super(h, e, type);
        this.point = point;
        this.points = points;
    }

    public final TouchPoint getTouchPoint() { return point; }
    public final List<TouchPoint> getTouchPoints() { return points; }
    public final int getTouchCount() { return points.size(); }
}
