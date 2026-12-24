package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;

/** A stage opening or closing; consuming a close request keeps the window open. */
public class WindowEvent extends Event {
    public static final EventType<WindowEvent> ANY = new EventType<>(Event.ANY, "WINDOW");
    public static final EventType<WindowEvent> WINDOW_SHOWN = new EventType<>(ANY, "WINDOW_SHOWN");
    public static final EventType<WindowEvent> WINDOW_HIDING = new EventType<>(ANY, "WINDOW_HIDING");
    public static final EventType<WindowEvent> WINDOW_HIDDEN = new EventType<>(ANY, "WINDOW_HIDDEN");
    public static final EventType<WindowEvent> WINDOW_CLOSE_REQUEST = new EventType<>(ANY, "WINDOW_CLOSE_REQUEST");

    public WindowEvent(EventType<? extends WindowEvent> type) { super(type); }
}
