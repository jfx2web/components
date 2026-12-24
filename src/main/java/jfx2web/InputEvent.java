package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSBody;

/** An event from the mouse or keyboard, with the modifier keys held. {@link #consume} stops it from going on. */
public abstract class InputEvent extends Event {
    private final boolean shift, control, alt, meta;

    InputEvent(Handlers h, JsEvent e, EventType<? extends Event> type) {
        super(h.owner, h.target(e.getTarget()), type);
        shift = e.getShiftKey();
        control = e.getCtrlKey();
        alt = e.getAltKey();
        meta = e.getMetaKey();
    }

    /** What consuming means to the browser. */
    void after(JsEvent e) { if (isConsumed()) e.stopPropagation(); }

    public boolean isShiftDown() { return shift; }
    public boolean isControlDown() { return control; }
    public boolean isAltDown() { return alt; }
    public boolean isMetaDown() { return meta; }
    /** Control, or Command on a Mac. */
    public boolean isShortcutDown() { return mac() ? meta : control; }

    @JSBody(script = "return navigator.platform.startsWith('Mac');")
    static native boolean mac();
}
