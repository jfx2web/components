package luvmlfx;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

/** A DOM event: mouse, key, wheel and drag events share this view. */
interface JsEvent extends JSObject {
    @JSProperty JSObject getTarget();
    @JSProperty JSObject getRelatedTarget();
    @JSProperty double getClientX();
    @JSProperty double getClientY();
    @JSProperty double getScreenX();
    @JSProperty double getScreenY();
    @JSProperty double getDeltaX();
    @JSProperty double getDeltaY();
    @JSProperty int getButton();
    @JSProperty int getButtons();
    @JSProperty int getDetail();
    @JSProperty int getKeyCode();
    @JSProperty String getKey();
    @JSProperty boolean getShiftKey();
    @JSProperty boolean getCtrlKey();
    @JSProperty boolean getAltKey();
    @JSProperty boolean getMetaKey();
    @JSProperty JsTransfer getDataTransfer();
    void preventDefault();
    void stopPropagation();
}
