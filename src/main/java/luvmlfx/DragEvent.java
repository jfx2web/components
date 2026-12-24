package luvmlfx;

import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** A drag over, into, out of or onto a node, and its end at the source. */
public class DragEvent extends LocatedEvent {
    public static final EventType<DragEvent> ANY = new EventType<>(Event.ANY, "DRAG");
    public static final EventType<DragEvent> DRAG_ENTERED = new EventType<>(ANY, "DRAG_ENTERED");
    public static final EventType<DragEvent> DRAG_EXITED = new EventType<>(ANY, "DRAG_EXITED");
    public static final EventType<DragEvent> DRAG_OVER = new EventType<>(ANY, "DRAG_OVER");
    public static final EventType<DragEvent> DRAG_DROPPED = new EventType<>(ANY, "DRAG_DROPPED");
    public static final EventType<DragEvent> DRAG_DONE = new EventType<>(ANY, "DRAG_DONE");

    static {
        Source.ALL.put(DRAG_ENTERED, (h, c) -> h.listen("dragenter", c, (el, e) -> fromOutside(el, e) ? new DragEvent(h, el, e, DRAG_ENTERED) : null));
        Source.ALL.put(DRAG_EXITED, (h, c) -> h.listen("dragleave", c, (el, e) -> fromOutside(el, e) ? new DragEvent(h, el, e, DRAG_EXITED) : null));
        Source.ALL.put(DRAG_OVER, (h, c) -> h.listen("dragover", c, (el, e) -> new DragEvent(h, el, e, DRAG_OVER)));
        Source.ALL.put(DRAG_DROPPED, (h, c) -> h.listen("drop", c, (el, e) -> new DragEvent(h, el, e, DRAG_DROPPED)));
        Source.ALL.put(DRAG_DONE, (h, c) -> h.listen("dragend", c, (el, e) -> new DragEvent(h, el, e, DRAG_DONE)));
        Source.ALL.put(ANY, (h, c) -> {
            for (var type : new EventType<?>[] {DRAG_ENTERED, DRAG_EXITED, DRAG_OVER, DRAG_DROPPED, DRAG_DONE}) Source.ALL.get(type).wire(h, c);
        });
    }

    /** Moving between a node's own parts is neither entering nor leaving it. */
    private static boolean fromOutside(JSObject el, JsEvent e) {
        var other = e.getRelatedTarget();
        return other == null || !Js.contains(el, other);
    }

    private final JsTransfer data;
    private TransferMode accepted;
    private boolean completed;

    DragEvent(Handlers h, JSObject el, JsEvent e, EventType<DragEvent> type) {
        super(h, el, e, type);
        data = e.getDataTransfer();
    }

    public final Dragboard getDragboard() { return new Dragboard(data); }
    /** The node the drag started on; null when it came from outside the page. */
    public final Node getGestureSource() { return Drag.source; }
    public final Object getGestureTarget() { return getSource(); }

    public void acceptTransferModes(TransferMode... modes) {
        var allowed = data.getEffectAllowed().toLowerCase();
        var files = new Dragboard(data).hasFiles();
        // as JavaFX on the desktop: Ctrl copies, else move before copy; files from outside are copied
        var order = isControlDown() || files ? new TransferMode[] {TransferMode.COPY, TransferMode.MOVE, TransferMode.LINK}
            : new TransferMode[] {TransferMode.MOVE, TransferMode.COPY, TransferMode.LINK};
        for (var mode : order) {
            if (!(allowed.equals("all") || allowed.equals("uninitialized") || allowed.contains(mode.css()))) continue;
            for (var m : modes) if (m == mode) { accepted = mode; return; }
        }
    }

    public final TransferMode getAcceptedTransferMode() { return accepted; }

    /** In DRAG_DONE: what was done, null when the drop failed. */
    public final TransferMode getTransferMode() { return accepted != null ? accepted : TransferMode.of(data.getDropEffect()); }

    public final void setDropCompleted(boolean value) { completed = value; }
    public final boolean isDropCompleted() { return getEventType() == DRAG_DONE ? getTransferMode() != null : completed; }

    @Override
    void after(JsEvent e) {
        super.after(e);
        if (getEventType() == DRAG_OVER && accepted != null) {
            e.preventDefault();
            data.setDropEffect(accepted.css());
        } else if (getEventType() == DRAG_DROPPED) {
            e.preventDefault();
            result(data, completed);
        }
    }

    /** The source learns from dropEffect whether any handler completed the drop. */
    @JSBody(params = {"d", "ok"}, script = "if (ok) d.__luvDone = true; else if (!d.__luvDone) d.dropEffect = 'none';")
    private static native void result(JsTransfer d, boolean ok);
}
