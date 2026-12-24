package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The window of a {@link Dialog} on the web: a dialog element with a title bar around the pane. Keys: Enter, Esc. */
final class DialogStage extends Pane {
    final Dialog<?> dialog;

    DialogStage(Dialog<?> dialog) {
        this.dialog = dialog;
        getStyleClass().add("dialog-stage");
    }

    @Override
    protected MutableElement_I<?> render() {
        return dialog(div(class_("dialog-title"), span(class_("text"), Bind.text(dialog.title)),
            button(typeButton(), class_("dialog-close"), attr("aria-label", "Close"), new OnAttach("close", this::cross))),
            childrenFragment(), new OnAttach("stage", this::listen));
    }

    private void cross(JSObject el) { PopupDom.listen(el, "click", e -> dialog.requestClose()); }

    private void listen(JSObject el) {
        PopupDom.listen(el, "cancel", e -> {
            PopupDom.prevent(e);
            dialog.requestClose();
        });
        PopupDom.listen(el, "keydown", e -> {
            var key = PopupDom.key(e);
            if (key.equals("Escape")) {
                PopupDom.prevent(e);
                dialog.requestClose();
            } else if (key.equals("Enter") && !PopupDom.within(PopupDom.target(e), "button, a[href], textarea, [contenteditable]")) {
                PopupDom.prevent(e);
                dialog.fireDefault();
            }
        });
    }
}
