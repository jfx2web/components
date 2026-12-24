package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleBooleanProperty;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;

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
        return div(attr("role", "tab"), styleAttr("position:relative"), Bind.attr("aria-disabled", tab.disable), Pseudo.of("top", new SimpleBooleanProperty(true)), Pseudo.of("selected", tab.selected),
            Bind.attr("tabindex", tab.selected.map(s -> s ? "0" : "-1")), Bind.attr("aria-selected", tab.selected),
            onclick(() -> { if (!tab.isDisable()) pane.getSelectionModel().select(tab); }), onkeydown(this::key),
            div(class_("tab-container"), styleAttr("display:flex;align-items:center"),
                span(class_("tab-label"), Bind.text(tab.text)),
                span(class_("tab-close-button"), Bind.style("display", closes.map(c -> c ? "inline-block" : "none")), onclick(this::close)),
                div(class_("focus-indicator"), styleAttr("position:absolute;inset:0;pointer-events:none"))));
    }

    private void close(DomEvent e) {
        e.stopPropagation();
        if (!tab.isDisable()) pane.close(tab);
    }

    private void key(DomEvent e) {
        var tabs = pane.getTabs();
        var from = tabs.indexOf(tab);
        var step = 1;
        switch (e.key()) {
            case "ArrowRight" -> from++;
            case "ArrowLeft" -> { from--; step = -1; }
            case "Home" -> from = 0;
            case "End" -> { from = tabs.size() - 1; step = -1; }
            default -> { return; }
        }
        e.preventDefault();
        for (var i = from; i >= 0 && i < tabs.size(); i += step) if (!tabs.get(i).isDisable()) { pane.focus(tabs.get(i)); return; }
    }
}
