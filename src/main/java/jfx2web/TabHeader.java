package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The header of one tab, and the content area that goes with it. */
final class TabHeader extends Node {
    final TabPane pane;
    final Tab tab;
    final Slot body = Slot.filled("tab-content-area", attr("role", "tabpanel"), styleAttr("flex:1;min-width:0;min-height:0;"
        + "grid-template-columns:minmax(0,1fr);grid-template-rows:minmax(0,1fr)"));

    TabHeader(TabPane pane, Tab tab) {
        this.pane = pane;
        this.tab = tab;
        getStyleClass().add("tab");
        disable.bind(tab.disable);
        body.disable.bind(tab.disable);
        body.managed.bind(tab.selected);
        if (tab.getTooltip() != null) Tooltip.install(this, tab.getTooltip());
        tab.tooltipProperty().addListener((o, was, now) -> {
            if (was != null) Tooltip.uninstall(this, was);
            if (now != null) Tooltip.install(this, now);
        });
        body.show(tab.getContent());
        tab.content.addListener((o, was, now) -> body.show(now));
    }

    @Override
    protected MutableElement_I<?> render() {
        var closes = Bindings.createBooleanBinding(() -> tab.isClosable() && switch (pane.getTabClosingPolicy()) {
            case ALL_TABS -> true;
            case SELECTED_TAB -> tab.isSelected();
            case UNAVAILABLE -> false;
        }, tab.closable, tab.selected, pane.tabClosingPolicy);
        return div(attr("role", "tab"), styleAttr("position:relative"), Bind.attr("aria-disabled", tab.disable), pane.on(Side.TOP), pane.on(Side.RIGHT),
            pane.on(Side.BOTTOM), pane.on(Side.LEFT), Pseudo.of("selected", tab.selected),
            Bind.attr("tabindex", tab.selected.map(s -> s ? "0" : "-1")), Bind.attr("aria-selected", tab.selected),
            onclick(() -> { if (!tab.isDisable()) pane.getSelectionModel().select(tab); }), onkeydown(this::key),
            div(class_("tab-container"), styleAttr("display:flex;align-items:center"),
                span(class_("tab-graphic"), new OnAttach("graphic", this::followGraphic)), span(class_("tab-label"), Bind.text(tab.text)),
                span(class_("tab-close-button"), Bind.style("display", closes.map(c -> c ? "inline-block" : "none")), onclick(this::close)),
                div(class_("focus-indicator"), styleAttr("position:absolute;inset:0;pointer-events:none"))));
    }

    private void followGraphic(JSObject slot) {
        show(slot, tab.getGraphic());
        turn(slot);
        tab.graphic.addListener((o, was, now) -> {
            if (was != null && was.owner == pane) was.owner = null;
            show(slot, now);
        });
        pane.rotateGraphic.addListener((o, was, now) -> turn(slot));
        pane.side.addListener((o, was, now) -> turn(slot));
    }

    private void show(JSObject slot, Node node) {
        Dom.clear(slot);
        Dom.style(slot, "display", node == null ? "none" : "inline-flex");
        if (node == null) return;
        node.owner = pane;
        Dom.append(slot, Live.create(node));
    }

    private void turn(JSObject slot) {
        var at = pane.getSide();
        Dom.style(slot, "transform", !pane.isRotateGraphic() || at.isHorizontal() ? null : at == Side.LEFT ? "rotate(-90deg)" : "rotate(90deg)");
    }

    private void close(DomEvent e) {
        e.stopPropagation();
        if (!tab.isDisable()) pane.close(tab);
    }

    private void key(DomEvent e) {
        var tabs = pane.getTabs();
        var upright = pane.getSide().isVertical();
        var from = tabs.indexOf(tab);
        var step = 1;
        switch (e.key()) {
            case "ArrowRight", "ArrowDown" -> { if (upright != e.key().equals("ArrowDown")) return; from++; }
            case "ArrowLeft", "ArrowUp" -> { if (upright != e.key().equals("ArrowUp")) return; from--; step = -1; }
            case "Home" -> from = 0;
            case "End" -> { from = tabs.size() - 1; step = -1; }
            default -> { return; }
        }
        e.preventDefault();
        for (var i = from; i >= 0 && i < tabs.size(); i += step) if (!tabs.get(i).isDisable()) { pane.focus(tabs.get(i)); return; }
    }
}
