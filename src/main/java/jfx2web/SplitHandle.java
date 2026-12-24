package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The element of a divider: dragged with the pointer, or moved with the arrow keys once it has the focus. */
final class SplitHandle extends Node {
    final SplitPane pane;
    final SplitDivider divider;

    SplitHandle(SplitPane pane, SplitDivider divider) {
        this.pane = pane;
        this.divider = divider;
        getStyleClass().add("split-pane-divider");
    }

    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        var across = pane.orientation.map(o -> o == Orientation.HORIZONTAL);
        return div(attr("tabindex", "0"), attr("role", "separator"),
            styleAttr("flex:0 0 auto;align-items:center;justify-content:center;touch-action:none"),
            Bind.style("cursor", across.map(a -> a ? "col-resize" : "row-resize")),
            Bind.style("min-width", across.map(a -> a ? "6px" : "0px")), Bind.style("min-height", across.map(a -> a ? "0px" : "6px")),
            Bind.attr("aria-valuenow", divider.position.map(p -> Math.round(p.doubleValue() * 100))),
            div(Bind.attr("class", across.map(a -> a ? "horizontal-grabber" : "vertical-grabber"))),
            onpointerdown(e -> Dom.drag((JSObject) e.raw(), pane.across(), at -> pane.move(divider, at))),
            onkeydown(this::key));
    }

    private void key(DomEvent e) {
        var step = switch (e.key()) {
            case "ArrowLeft" -> pane.across() ? -0.02 : 0;
            case "ArrowRight" -> pane.across() ? 0.02 : 0;
            case "ArrowUp" -> pane.across() ? 0 : -0.02;
            case "ArrowDown" -> pane.across() ? 0 : 0.02;
            case "Home" -> -1.0;
            case "End" -> 1.0;
            default -> 0.0;
        };
        if (step == 0) return;
        e.preventDefault();
        pane.move(divider, divider.getPosition() + step);
    }
}
