package jfx2web;

import javafx.event.Event;
import javafx.event.EventType;

/** A key event, as JavaFX's: code on pressed and released, character on typed. */
public class KeyEvent extends InputEvent {
    public static final EventType<KeyEvent> ANY = new EventType<>(Event.ANY, "KEY");
    public static final EventType<KeyEvent> KEY_PRESSED = new EventType<>(ANY, "KEY_PRESSED");
    public static final EventType<KeyEvent> KEY_RELEASED = new EventType<>(ANY, "KEY_RELEASED");
    public static final EventType<KeyEvent> KEY_TYPED = new EventType<>(ANY, "KEY_TYPED");

    static {
        Source.ALL.put(KEY_PRESSED, (h, c) -> h.listen("keydown", c, (el, e) -> new KeyEvent(h, e, KEY_PRESSED)));
        Source.ALL.put(KEY_RELEASED, (h, c) -> h.listen("keyup", c, (el, e) -> new KeyEvent(h, e, KEY_RELEASED)));
        Source.ALL.put(KEY_TYPED, (h, c) -> h.listen("keypress", c, (el, e) -> new KeyEvent(h, e, KEY_TYPED)));
        Source.ALL.put(ANY, (h, c) -> {
            for (var type : new EventType<?>[] {KEY_PRESSED, KEY_RELEASED, KEY_TYPED}) Source.ALL.get(type).wire(h, c);
        });
    }

    private final KeyCode code;
    private final String text, character;

    KeyEvent(Handlers h, JsEvent e, EventType<KeyEvent> type) {
        super(h, e, type);
        var key = e.getKey();
        var typed = key.length() == 1 ? key : key.equals("Enter") ? "\r" : "";
        var isTyped = type == KEY_TYPED;
        code = isTyped ? KeyCode.UNDEFINED : KeyCode.fromBrowser(e.getKeyCode());
        text = isTyped ? "" : typed;
        character = isTyped ? typed : "";
    }

    /** A consumed key does not do the browser's own thing. A consumed printable key is still typed, as in JavaFX (consume KEY_TYPED to stop that). */
    @Override
    void after(JsEvent e) {
        super.after(e);
        if (isConsumed() && (getEventType() != KEY_PRESSED || e.getKey().length() > 1 || e.getCtrlKey() || e.getMetaKey() || e.getAltKey()))
            e.preventDefault();
    }

    public final KeyCode getCode() { return code; }
    public final String getText() { return text; }
    public final String getCharacter() { return character; }
}
