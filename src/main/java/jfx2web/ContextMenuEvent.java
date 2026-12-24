package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** A request for a context menu (right click, menu key). A page that handles it does not get the browser's menu as well. */
public class ContextMenuEvent extends LocatedEvent {
    public static final EventType<ContextMenuEvent> ANY = new EventType<>(Event.ANY, "CONTEXTMENU");
    public static final EventType<ContextMenuEvent> CONTEXT_MENU_REQUESTED = new EventType<>(ANY, "CONTEXTMENUREQUESTED");

    static {
        Source source = (h, c) -> h.listen("contextmenu", c, (el, e) -> new ContextMenuEvent(h, el, e));
        Source.ALL.put(ANY, source);
        Source.ALL.put(CONTEXT_MENU_REQUESTED, source);
    }

    private final boolean keyboard;

    ContextMenuEvent(Handlers h, JSObject el, JsEvent e) {
        super(h, el, e, CONTEXT_MENU_REQUESTED);
        keyboard = e.getButton() != 2;
    }

    @Override
    void after(JsEvent e) {
        super.after(e);
        e.preventDefault();
    }

    public final boolean isKeyboardTrigger() { return keyboard; }
}
