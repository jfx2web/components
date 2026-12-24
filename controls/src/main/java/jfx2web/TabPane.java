package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.TabPaneCss;

/** A row of tab headers beside the content of the selected tab, on any side. Arrow keys, Home and End move between the headers. */
public class TabPane extends Control {
    /** Which closable tabs show a close button. */
    public enum TabClosingPolicy { SELECTED_TAB, ALL_TABS, UNAVAILABLE }
    /** Whether tabs may be dragged to another place. */
    public enum TabDragPolicy { FIXED, REORDER }
    /** The style class that draws the headers without their background band. */
    public static final String STYLE_CLASS_FLOATING = "floating";

    final ObjectProperty<Side> side = new SimpleObjectProperty<>(this, "side", Side.TOP);
    final BooleanProperty rotateGraphic = new SimpleBooleanProperty(this, "rotateGraphic");
    private TabDragPolicy tabDragPolicy = TabDragPolicy.FIXED;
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
        side.addListener((o, was, now) -> turnStrip());
        headerArea.getChildren().addAll(background, strip);
        selection.selectedItemProperty().addListener((o, was, now) -> {
            if (was != null) was.selected.set(false);
            if (now != null) now.selected.set(true);
        });
        this.tabs.addListener((ListChangeListener<Tab>) c -> rebuild());
        getChildren().add(headerArea);
        this.tabs.addAll(tabs);
    }

    /** Beside the content the headers read along the side, the first at the top, as JavaFX turns them. */
    private void turnStrip() {
        strip.whenShown(el -> {
            var at = getSide();
            Dom.style(el, "writing-mode", at == Side.LEFT ? "sideways-lr" : at == Side.RIGHT ? "vertical-rl" : null);
            Dom.style(el, "flex-direction", at == Side.LEFT ? "row-reverse" : null);
        });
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
        sync(getChildren(), areas);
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
        return div(on(Side.TOP), on(Side.RIGHT), on(Side.BOTTOM), on(Side.LEFT), styleAttr("min-width:0;min-height:0"),
            Bind.style("flex-direction", side.map(s -> switch (s) {
                case TOP -> "column";
                case BOTTOM -> "column-reverse";
                case LEFT -> "row";
                case RIGHT -> "row-reverse";
            })), childrenFragment());
    }

    Binding on(Side at) { return Bind.pseudoClass(at.name().toLowerCase(), side.map(s -> s == at)); }

    public final ObjectProperty<Side> sideProperty() { return side; }
    public final Side getSide() { return side.get(); }
    public final void setSide(Side value) { side.set(value); }
    public final BooleanProperty rotateGraphicProperty() { return rotateGraphic; }
    public final boolean isRotateGraphic() { return rotateGraphic.get(); }
    public final void setRotateGraphic(boolean value) { rotateGraphic.set(value); }
    /** Accepted and without effect: tabs stay where they are. */
    public final TabDragPolicy getTabDragPolicy() { return tabDragPolicy; }
    public final void setTabDragPolicy(TabDragPolicy value) { tabDragPolicy = value; }

    public final ObservableList<Tab> getTabs() { return tabs; }
    public final SingleSelectionModel<Tab> getSelectionModel() { return selection; }
    public final ObjectProperty<TabClosingPolicy> tabClosingPolicyProperty() { return tabClosingPolicy; }
    public final TabClosingPolicy getTabClosingPolicy() { return tabClosingPolicy.get(); }
    public final void setTabClosingPolicy(TabClosingPolicy value) { tabClosingPolicy.set(value); }

    /** A tab's graphic belongs to this pane. */
    void keep(Node graphic) { hold(graphic); }
    void letGoOf(Node graphic) { letGo(graphic); }
}
