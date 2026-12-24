package luvmlfx;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** An event at a place: relative to the source (x, y), in the window (sceneX, sceneY) and on the screen. CSS pixels. */
public abstract class LocatedEvent extends InputEvent {
    private final double x, y, sceneX, sceneY, screenX, screenY;

    LocatedEvent(Handlers h, JSObject el, JsEvent e, EventType<? extends Event> type) {
        super(h, e, type);
        var box = Js.rect(el);
        sceneX = e.getClientX();
        sceneY = e.getClientY();
        x = sceneX - box.getX();
        y = sceneY - box.getY();
        screenX = e.getScreenX();
        screenY = e.getScreenY();
    }

    public final double getX() { return x; }
    public final double getY() { return y; }
    public final double getSceneX() { return sceneX; }
    public final double getSceneY() { return sceneY; }
    public final double getScreenX() { return screenX; }
    public final double getScreenY() { return screenY; }
}
