package jfx2web;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;

import static luvml.A.*;
import static luvml.E.*;

import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The element of a divider: dragged with the pointer, or moved with the arrow keys once it has the focus. */
public final class SplitHandle extends Node {
    final SplitPane pane;
    final SplitDivider divider;

    public SplitHandle(SplitPane pane, SplitDivider divider) {
        this.pane = pane;
        this.divider = divider;
        getStyleClass().add("split-pane-divider");
    }

    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        var across = pane.web_orientation.map(o -> o == Orientation.HORIZONTAL);
        return div(attr("tabindex", "0"), attr("role", "separator"),
            styleAttr("flex:0 0 auto;align-items:center;justify-content:center;touch-action:none"),
            Bind.style("cursor", across.map(a -> a ? "col-resize" : "row-resize")),
            Bind.style("min-width", across.map(a -> a ? "6px" : "0px")), Bind.style("min-height", across.map(a -> a ? "0px" : "6px")),
            Bind.attr("aria-valuenow", divider.position.map(p -> Math.round(p.doubleValue() * 100))),
            div(Bind.attr("class", across.map(a -> a ? "horizontal-grabber" : "vertical-grabber"))),
            onpointerdown(e -> drag((JSObject) e.raw(), pane.web_across(), at -> pane.web_move(divider, at))),
            onkeydown(this::key));
    }

    private void key(DomEvent e) {
        var step = switch (e.key()) {
            case "ArrowLeft" -> pane.web_across() ? -0.02 : 0;
            case "ArrowRight" -> pane.web_across() ? 0.02 : 0;
            case "ArrowUp" -> pane.web_across() ? 0 : -0.02;
            case "ArrowDown" -> pane.web_across() ? 0 : 0.02;
            case "Home" -> -1.0;
            case "End" -> 1.0;
            default -> 0.0;
        };
        if (step == 0) return;
        e.preventDefault();
        pane.web_move(divider, divider.getPosition() + step);
    }

    /** Follows the pointer from this pointerdown until it is released, as a fraction of the box of the divider's parent. */
    @JSBody(params = {"down", "across", "at"}, script = "var handle = down.currentTarget || down.target.closest('.split-pane-divider'); var owner = handle.parentNode;"
        + "function dragged(ev) { var area = owner.getBoundingClientRect(); at(across ? (ev.clientX - area.left) / area.width : (ev.clientY - area.top) / area.height); }"
        + "function released() { handle.removeEventListener('pointermove', dragged); handle.removeEventListener('pointerup', released); handle.removeEventListener('pointercancel', released); }"
        + "handle.setPointerCapture(down.pointerId); handle.addEventListener('pointermove', dragged); handle.addEventListener('pointerup', released); handle.addEventListener('pointercancel', released);"
        + "down.preventDefault(); handle.focus();")
    private static native void drag(JSObject down, boolean across, Fraction at);
}
