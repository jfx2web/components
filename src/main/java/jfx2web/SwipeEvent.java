package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A quick stroke of a finger across the screen. */
public class SwipeEvent extends GestureEvent {
    public static final EventType<SwipeEvent> ANY = new EventType<>(Event.ANY, "ANY_SWIPE");
    public static final EventType<SwipeEvent> SWIPE_LEFT = new EventType<>(ANY, "SWIPE_LEFT");
    public static final EventType<SwipeEvent> SWIPE_RIGHT = new EventType<>(ANY, "SWIPE_RIGHT");
    public static final EventType<SwipeEvent> SWIPE_UP = new EventType<>(ANY, "SWIPE_UP");
    public static final EventType<SwipeEvent> SWIPE_DOWN = new EventType<>(ANY, "SWIPE_DOWN");

    static { Gestures.register(ANY, SWIPE_LEFT, SWIPE_RIGHT, SWIPE_UP, SWIPE_DOWN); }

    SwipeEvent(Handlers h, JSObject el, JsEvent e, EventType<SwipeEvent> type) { super(h, el, e, type, true); }

    public final int getTouchCount() { return 1; }
}
