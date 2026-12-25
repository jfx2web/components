package jfx2web;

import javafx.scene.control.Dialog;
import javafx.scene.layout.Pane;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The window of a {@link Dialog} on the web: a dialog element with a title bar around the pane. Keys: Enter, Esc. */
public final class DialogStage extends Pane {
    final Dialog<?> dialog;

    public DialogStage(Dialog<?> dialog) {
        this.dialog = dialog;
        getStyleClass().add("dialog-stage");
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return dialog(div(class_("dialog-title"), span(class_("text"), Bind.text(dialog.web_title)),
            button(typeButton(), class_("dialog-close"), attr("aria-label", "Close"), Bind.element("close", this::cross))),
            web_childrenFragment(), Bind.element("stage", this::listen));
    }

    private void cross(JSObject el) { PopupDom.listen(el, "click", e -> dialog.web_requestClose()); }

    private void listen(JSObject el) {
        PopupDom.listen(el, "cancel", e -> {
            PopupDom.prevent(e);
            dialog.web_requestClose();
        });
        PopupDom.listen(el, "keydown", e -> {
            var key = PopupDom.key(e);
            if (key.equals("Escape")) {
                PopupDom.prevent(e);
                dialog.web_requestClose();
            } else if (key.equals("Enter") && !PopupDom.within(PopupDom.target(e), "button, a[href], textarea, [contenteditable]")) {
                PopupDom.prevent(e);
                dialog.web_fireDefault();
            }
        });
    }
}
