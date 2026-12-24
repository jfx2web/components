package luvmlfx;

/** The drag in progress: what it started from, and what was put on it (the browser hides that until the drop). */
final class Drag {
    private Drag() {}

    /** The data of the dragstart being handled. */
    static JsTransfer starting;
    static boolean started;
    static Node source;
    static ClipboardContent content;

    static Dragboard start(Node from, TransferMode... modes) {
        if (starting == null) throw new IllegalStateException("startDragAndDrop is for the onDragDetected handler");
        var copy = false;
        var move = false;
        var link = false;
        for (var mode : modes) {
            copy |= mode == TransferMode.COPY;
            move |= mode == TransferMode.MOVE;
            link |= mode == TransferMode.LINK;
        }
        starting.setEffectAllowed(copy && move && link ? "all" : copy && move ? "copyMove" : copy && link ? "copyLink"
            : move && link ? "linkMove" : move ? "move" : link ? "link" : "copy");
        // Firefox starts no drag without data
        starting.setData("application/x-luvmlfx", "");
        started = true;
        source = from;
        content = null;
        Js.once(from.element, "dragend", e -> {
            source = null;
            content = null;
        });
        return new Dragboard(starting);
    }
}
