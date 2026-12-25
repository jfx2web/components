package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript that the field controls need. */
public final class FieldDom {
    private FieldDom() {}

    @JSBody(params = {"e"}, script = "return e.button === 0;")
    static native boolean mainButton(JSObject e);

    @JSBody(params = {"e"}, script = "return e.detail === 0;")
    static native boolean byKey(JSObject e);

    /** The browser's own colour chooser, from a hidden input of type color. */
    @JSBody(params = {"input", "value"}, script = "input.value = value; if (input.showPicker) input.showPicker(); else input.click();")
    static native void chooseColor(JSObject input, String value);

    @JSBody(params = {"el"}, script = "el.select();")
    public static native void selectAll(JSObject el);

    @JSBody(params = {"el", "at"}, script = "if (el.setSelectionRange) el.setSelectionRange(at, at);")
    public static native void caret(JSObject el, int at);

    @JSBody(params = {"input"}, script = "return input.value;")
    static native String value(JSObject input);
}
