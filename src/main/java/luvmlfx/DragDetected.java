package luvmlfx;

import javafx.event.EventType;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** DRAG_DETECTED is the browser's dragstart: the element becomes draggable, and a drag goes on only if startDragAndDrop is called. */
final class DragDetected {
    private DragDetected() {}

    static final EventType<MouseEvent> TYPE = new EventType<>(MouseEvent.ANY, "DRAG_DETECTED");

    static {
        Source.ALL.put(TYPE, (h, capture) -> {
            h.element(el -> Dom.attr(el, "draggable", "true"));
            h.listen("dragstart", capture, (el, e) -> {
                if (Drag.starting != e.getDataTransfer()) {
                    Drag.starting = e.getDataTransfer();
                    Drag.started = false;
                }
                return new Detected(h, el, e);
            });
        });
    }

    private static final class Detected extends MouseEvent {
        Detected(Handlers h, JSObject el, JsEvent e) { super(h, el, e, TYPE); }

        @Override
        void after(JsEvent e) {
            super.after(e);
            // nothing above can still start it: no drag
            if (!Drag.started && (isConsumed() || !outerDraggable(e))) e.preventDefault();
        }
    }

    @JSBody(params = {"e"}, script = "var p = e.currentTarget && e.currentTarget.parentElement; return !!(p && p.closest('[draggable=true]'));")
    private static native boolean outerDraggable(JsEvent e);
}
