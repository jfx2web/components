package javafx.scene.web;

import javafx.event.Event;
import javafx.event.EventType;

/** What the {@link WebEngine} could not do. */
public class WebErrorEvent extends Event {
    static final EventType<Event> ERROR = new EventType<>(Event.ANY, "LUVMLFX_WEB_ERROR");
    final String message;

    WebErrorEvent(String message) {
        super(ERROR);
        this.message = message;
    }

    public String getMessage() { return message; }
}
