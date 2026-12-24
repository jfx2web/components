package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import luvx.mutable.MutableElement_I;
import luvsfx.modena.TabPaneCss;

/** A row of tab headers over the content of the selected tab. Arrow keys, Home and End move between the headers. */
public class TabPane extends Control {
    final ObservableList<Tab> tabs = FXCollections.observableArrayList();
    final SingleSelectionModel<Tab> selection = new SingleSelectionModel<>(tabs);
    final ObjectProperty<TabClosingPolicy> tabClosingPolicy = new SimpleObjectProperty<>(this, "tabClosingPolicy", TabClosingPolicy.SELECTED_TAB);
    private final Map<Tab, TabHeader> headers = new IdentityHashMap<>();
    private final Slot strip = new Slot("headers-region", attr("role", "tablist"), styleAttr("position:relative;flex-wrap:wrap")).display("flex");
    private final Slot headerArea = new Slot("tab-header-area", styleAttr("position:relative;flex:0 0 auto"));

    public TabPane(Tab... tabs) {
        getStyleClass().add("tab-pane");
        Theme.needs("tab-pane", TabPaneCss::rules);
        var background = new Slot("tab-header-background", styleAttr("position:absolute;inset:0"));
        headerArea.getChildren().addAll(background, strip);
        selection.selectedItemProperty().addListener((o, was, now) -> {
            if (was != null) was.selected.set(false);
            if (now != null) now.selected.set(true);
        });
        this.tabs.addListener((ListChangeListener<Tab>) c -> rebuild());
        children.add(headerArea);
        this.tabs.addAll(tabs);
    }

    private void rebuild() {
        headers.keySet().removeIf(tab -> {
            if (tabs.contains(tab)) return false;
            tab.selected.set(false);
            return true;
        });
        var strips = new ArrayList<Node>();
        var areas = new ArrayList<Node>();
        areas.add(headerArea);
        for (var tab : tabs) {
            var header = headers.computeIfAbsent(tab, t -> new TabHeader(this, t));
            strips.add(header);
            areas.add(header.body);
        }
        sync(strip.getChildren(), strips);
        sync(children, areas);
        selection.itemsChanged();
    }

    void close(Tab tab) {
        if (!tabs.remove(tab)) return;
        if (tab.getOnClosed() != null) tab.getOnClosed().handle(new Event(tab, null, Event.ANY));
    }

    void focus(Tab tab) {
        selection.select(tab);
        headers.get(tab).requestFocus();
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        return div(Pseudo.of("top", new SimpleBooleanProperty(true)), styleAttr("flex-direction:column;min-width:0;min-height:0"), childrenFragment());
    }

    public final ObservableList<Tab> getTabs() { return tabs; }
    public final SingleSelectionModel<Tab> getSelectionModel() { return selection; }
    public final ObjectProperty<TabClosingPolicy> tabClosingPolicyProperty() { return tabClosingPolicy; }
    public final TabClosingPolicy getTabClosingPolicy() { return tabClosingPolicy.get(); }
    public final void setTabClosingPolicy(TabClosingPolicy value) { tabClosingPolicy.set(value); }
}
