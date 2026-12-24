package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A mouse event, as JavaFX's. */
public class MouseEvent extends LocatedEvent {
    public static final EventType<MouseEvent> ANY = new EventType<>(Event.ANY, "MOUSE");
    public static final EventType<MouseEvent> MOUSE_PRESSED = new EventType<>(ANY, "MOUSE_PRESSED");
    public static final EventType<MouseEvent> MOUSE_RELEASED = new EventType<>(ANY, "MOUSE_RELEASED");
    public static final EventType<MouseEvent> MOUSE_CLICKED = new EventType<>(ANY, "MOUSE_CLICKED");
    public static final EventType<MouseEvent> MOUSE_ENTERED = new EventType<>(ANY, "MOUSE_ENTERED");
    public static final EventType<MouseEvent> MOUSE_EXITED = new EventType<>(ANY, "MOUSE_EXITED");
    public static final EventType<MouseEvent> MOUSE_MOVED = new EventType<>(ANY, "MOUSE_MOVED");
    public static final EventType<MouseEvent> MOUSE_DRAGGED = new EventType<>(ANY, "MOUSE_DRAGGED");

    static {
        Source.ALL.put(MOUSE_PRESSED, (h, c) -> h.listen("mousedown", c, (el, e) -> new MouseEvent(h, el, e, MOUSE_PRESSED)));
        Source.ALL.put(MOUSE_RELEASED, (h, c) -> h.listen("mouseup", c, (el, e) -> new MouseEvent(h, el, e, MOUSE_RELEASED)));
        Source.ALL.put(MOUSE_CLICKED, MouseEvent::clicks);
        // entered and exited are each node's own: what a child enters is not the parent's event
        Source.ALL.put(MOUSE_ENTERED, (h, c) -> h.listen("mouseenter", c, (el, e) -> e.getTarget() == el ? new MouseEvent(h, el, e, MOUSE_ENTERED) : null));
        Source.ALL.put(MOUSE_EXITED, (h, c) -> h.listen("mouseleave", c, (el, e) -> e.getTarget() == el ? new MouseEvent(h, el, e, MOUSE_EXITED) : null));
        Source.ALL.put(MOUSE_MOVED, MouseEvent::moves);
        Source.ALL.put(MOUSE_DRAGGED, MouseEvent::drags);
        Source.ALL.put(ANY, (h, c) -> {
            for (var type : new EventType<?>[] {MOUSE_PRESSED, MOUSE_RELEASED, MOUSE_CLICKED, MOUSE_ENTERED, MOUSE_EXITED, MOUSE_MOVED, MOUSE_DRAGGED})
                Source.ALL.get(type).wire(h, c);
        });
    }

    private static void clicks(Handlers h, boolean capture) {
        for (var name : new String[] {"click", "auxclick"})
            // detail 0 is the keyboard activating a control, which JavaFX does not report as a click
            h.listen(name, capture, (el, e) -> e.getDetail() == 0 ? null : new MouseEvent(h, el, e, MOUSE_CLICKED));
    }

    private static void moves(Handlers h, boolean capture) {
        h.listen("mousemove", capture, (el, e) -> new MouseEvent(h, el, e, e.getButtons() == 0 ? MOUSE_MOVED : MOUSE_DRAGGED));
    }

    private static void drags(Handlers h, boolean capture) {
        h.element(MouseCapture::on);
        moves(h, capture);
    }

    private final MouseButton button;
    private final int clickCount, buttons;

    MouseEvent(Handlers h, JSObject el, JsEvent e, EventType<MouseEvent> type) {
        super(h, el, e, type);
        buttons = e.getButtons();
        clickCount = e.getDetail();
        button = type == MOUSE_DRAGGED ? held(buttons) : type == MOUSE_MOVED || type == MOUSE_ENTERED || type == MOUSE_EXITED ? MouseButton.NONE
            : switch (e.getButton()) {
                case 0 -> MouseButton.PRIMARY;
                case 1 -> MouseButton.MIDDLE;
                case 2 -> MouseButton.SECONDARY;
                case 3 -> MouseButton.BACK;
                case 4 -> MouseButton.FORWARD;
                default -> MouseButton.NONE;
            };
    }

    private static MouseButton held(int buttons) {
        return (buttons & 1) != 0 ? MouseButton.PRIMARY : (buttons & 4) != 0 ? MouseButton.MIDDLE : (buttons & 2) != 0 ? MouseButton.SECONDARY : MouseButton.NONE;
    }

    @Override
    void after(JsEvent e) {
        super.after(e);
        if (isConsumed() && getEventType() == MOUSE_PRESSED) e.preventDefault();
    }

    public final MouseButton getButton() { return button; }
    public final int getClickCount() { return clickCount; }
    public final boolean isPrimaryButtonDown() { return (buttons & 1) != 0; }
    public final boolean isSecondaryButtonDown() { return (buttons & 2) != 0; }
    public final boolean isMiddleButtonDown() { return (buttons & 4) != 0; }
}
