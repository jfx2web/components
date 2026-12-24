package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A turn of the wheel or a touchpad scroll. As in JavaFX a positive deltaY is a scroll up; the amounts are the browser's pixels. */
public class ScrollEvent extends LocatedEvent {
    public static final EventType<ScrollEvent> ANY = new EventType<>(Event.ANY, "ANY_SCROLL");
    public static final EventType<ScrollEvent> SCROLL = new EventType<>(ANY, "SCROLL");

    static {
        Source source = (h, c) -> h.listen("wheel", c, (el, e) -> new ScrollEvent(h, el, e));
        Source.ALL.put(ANY, source);
        Source.ALL.put(SCROLL, source);
    }

    private final double deltaX, deltaY;

    ScrollEvent(Handlers h, JSObject el, JsEvent e) {
        super(h, el, e, SCROLL);
        deltaX = -e.getDeltaX();
        deltaY = -e.getDeltaY();
    }

    @Override
    void after(JsEvent e) {
        super.after(e);
        if (isConsumed()) e.preventDefault();
    }

    public final double getDeltaX() { return deltaX; }
    public final double getDeltaY() { return deltaY; }
}
