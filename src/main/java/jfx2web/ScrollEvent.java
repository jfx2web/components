package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A turn of the wheel or a touchpad scroll. As in JavaFX a positive deltaY is a scroll up; the amounts are the browser's pixels. */
public class ScrollEvent extends LocatedEvent {
    public static final EventType<ScrollEvent> ANY = new EventType<>(Event.ANY, "ANY_SCROLL");
    public static final EventType<ScrollEvent> SCROLL = new EventType<>(ANY, "SCROLL");
    /** A finger on the screen starts and ends a scroll; a mouse wheel does neither, as in JavaFX. */
    public static final EventType<ScrollEvent> SCROLL_STARTED = new EventType<>(ANY, "SCROLL_STARTED");
    public static final EventType<ScrollEvent> SCROLL_FINISHED = new EventType<>(ANY, "SCROLL_FINISHED");

    static {
        Source source = (h, c) -> {
            h.listen("wheel", c, (el, e) -> e.getCtrlKey() ? null : new ScrollEvent(h, el, e));
            Gestures.follow(h, c);
        };
        Source.ALL.put(ANY, source);
        Source.ALL.put(SCROLL, source);
        Gestures.register(SCROLL_STARTED, SCROLL_FINISHED);
    }

    private final double deltaX, deltaY;
    private double totalX, totalY;

    ScrollEvent(Handlers h, JSObject el, JsEvent e) {
        super(h, el, e, SCROLL);
        deltaX = -e.getDeltaX();
        deltaY = -e.getDeltaY();
    }

    ScrollEvent(Handlers h, JSObject el, JsEvent e, EventType<ScrollEvent> type, double dx, double dy, double totalX, double totalY) {
        super(h, el, e, type);
        deltaX = dx;
        deltaY = dy;
        this.totalX = totalX;
        this.totalY = totalY;
    }

    public final double getTotalDeltaX() { return totalX; }
    public final double getTotalDeltaY() { return totalY; }
    public final boolean isInertia() { return false; }

    @Override
    void after(JsEvent e) {
        super.after(e);
        if (isConsumed()) e.preventDefault();
    }

    public final double getDeltaX() { return deltaX; }
    public final double getDeltaY() { return deltaY; }
}
