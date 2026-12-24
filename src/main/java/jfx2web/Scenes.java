package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** What a scene writes on its host element. */
final class Scenes {
    private Scenes() {}

    @JSBody(params = {"el", "w", "h"}, script = "if (w > 0) el.style.width = w + 'px'; if (h > 0) el.style.height = h + 'px';")
    static native void size(JSObject el, double w, double h);
}
