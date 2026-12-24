package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/**
 * What the pointer and wheel events of a browser say about a gesture, as JavaFX's GestureEvent. A computer with a mouse
 * sends none but Ctrl+wheel (a touchpad pinch), as JavaFX on such a computer sends none.
 */
public abstract class GestureEvent extends LocatedEvent {
    private final boolean direct;

    GestureEvent(Handlers h, JSObject el, JsEvent e, EventType<? extends Event> type, boolean direct) {
        super(h, el, e, type);
        this.direct = direct;
    }

    /** Whether it was made by fingers on the screen itself. */
    public final boolean isDirect() { return direct; }
    public final boolean isInertia() { return false; }
}
