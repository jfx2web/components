package jfx2web;

import javafx.scene.Node;

import static luvml.A.*;
import static luvml.E.*;

import javafx.util.Duration;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;

/** A small button that shows only a shape, inside a control: of a spinner, of the calendar's month and year, of a pagination. */
public final class Arrow extends Node {
    final String shape, label;
    final Runnable action;
    /** While held, the action runs again: after {@code initialDelay}, then every {@code repeatDelay}. Null: a plain click. */
    public Duration initialDelay, repeatDelay;
    private int timer = -1;

    public Arrow(String buttonClasses, String shape, String label, Runnable action) {
        for (var c : buttonClasses.split(" ")) getStyleClass().add(c);
        this.shape = shape;
        this.label = label;
        this.action = action;
    }

    public Arrow repeating() {
        initialDelay = Duration.millis(300);
        repeatDelay = Duration.millis(60);
        return this;
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return button(typeButton(), attr("tabindex", "-1"), attr("aria-label", label), span(class_(shape)), Bind.element("press", this::listen));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "pointerdown", e -> {
            if (repeatDelay == null || isDisable() || !FieldDom.mainButton(e)) return;
            PopupDom.prevent(e);
            stop();
            action.run();
            after(initialDelay);
        });
        PopupDom.listen(el, "pointerup", e -> stop());
        PopupDom.listen(el, "pointercancel", e -> stop());
        PopupDom.listen(el, "pointerleave", e -> stop());
        // a key or an assistive technology clicks without a pointer
        PopupDom.listen(el, "click", e -> { if (!isDisable() && (repeatDelay == null || FieldDom.byKey(e))) action.run(); });
    }

    private void after(Duration delay) {
        timer = Window.setTimeout(() -> {
            if (isDisable()) return;
            action.run();
            after(repeatDelay);
        }, (int) delay.toMillis());
    }

    void stop() {
        if (timer >= 0) Window.clearTimeout(timer);
        timer = -1;
    }
}
