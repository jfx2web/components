package javafx.scene.control;

import javafx.geometry.Side;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Binding;
import jfx2web.Dom;
import jfx2web.Slot;
import jfx2web.TabHeader;
import jfx2web.Theme;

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

    public final ObjectProperty<Side> web_side = new SimpleObjectProperty<>(this, "side", Side.TOP);
    public final BooleanProperty web_rotateGraphic = new SimpleBooleanProperty(this, "rotateGraphic");
    private TabDragPolicy tabDragPolicy = TabDragPolicy.FIXED;
    final ObservableList<Tab> tabs = FXCollections.observableArrayList();
    final SingleSelectionModel<Tab> selection = new SingleSelectionModel<>(tabs);
    public final ObjectProperty<TabClosingPolicy> web_tabClosingPolicy = new SimpleObjectProperty<>(this, "tabClosingPolicy", TabClosingPolicy.SELECTED_TAB);
    private final Map<Tab, TabHeader> headers = new IdentityHashMap<>();
    private final Slot strip = new Slot("headers-region", attr("role", "tablist"), styleAttr("position:relative;flex-wrap:wrap")).display("flex");
    private final Slot headerArea = new Slot("tab-header-area", styleAttr("position:relative;flex:0 0 auto"));

    public TabPane(Tab... tabs) {
        getStyleClass().add("tab-pane");
        Theme.needs("tab-pane", TabPaneCss::rules);
        var background = new Slot("tab-header-background", styleAttr("position:absolute;inset:0"));
        web_side.addListener((o, was, now) -> turnStrip());
        headerArea.getChildren().addAll(background, strip);
        selection.selectedItemProperty().addListener((o, was, now) -> {
            if (was != null) was.web_selected.set(false);
            if (now != null) now.web_selected.set(true);
        });
        this.tabs.addListener((ListChangeListener<Tab>) c -> rebuild());
        getChildren().add(headerArea);
        this.tabs.addAll(tabs);
    }

    /** Beside the content the headers read along the side, the first at the top, as JavaFX turns them. */
    private void turnStrip() {
        strip.web_whenShown(el -> {
            var at = getSide();
            Dom.style(el, "writing-mode", at == Side.LEFT ? "sideways-lr" : at == Side.RIGHT ? "vertical-rl" : null);
            Dom.style(el, "flex-direction", at == Side.LEFT ? "row-reverse" : null);
        });
    }

    private void rebuild() {
        headers.keySet().removeIf(tab -> {
            if (tabs.contains(tab)) return false;
            tab.web_selected.set(false);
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
        web_sync(strip.getChildren(), strips);
        web_sync(getChildren(), areas);
        selection.web_itemsChanged();
    }

    public void web_close(Tab tab) {
        if (!tabs.remove(tab)) return;
        if (tab.getOnClosed() != null) tab.getOnClosed().handle(new Event(tab, null, Event.ANY));
    }

    public void web_focus(Tab tab) {
        selection.select(tab);
        headers.get(tab).requestFocus();
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(web_on(Side.TOP), web_on(Side.RIGHT), web_on(Side.BOTTOM), web_on(Side.LEFT), styleAttr("min-width:0;min-height:0"),
            Bind.style("flex-direction", web_side.map(s -> switch (s) {
                case TOP -> "column";
                case BOTTOM -> "column-reverse";
                case LEFT -> "row";
                case RIGHT -> "row-reverse";
            })), web_childrenFragment());
    }

    public Binding web_on(Side at) { return Bind.pseudoClass(at.name().toLowerCase(), web_side.map(s -> s == at)); }

    public final ObjectProperty<Side> sideProperty() { return web_side; }
    public final Side getSide() { return web_side.get(); }
    public final void setSide(Side value) { web_side.set(value); }
    public final BooleanProperty rotateGraphicProperty() { return web_rotateGraphic; }
    public final boolean isRotateGraphic() { return web_rotateGraphic.get(); }
    public final void setRotateGraphic(boolean value) { web_rotateGraphic.set(value); }
    /** Accepted and without effect: tabs stay where they are. */
    public final TabDragPolicy getTabDragPolicy() { return tabDragPolicy; }
    public final void setTabDragPolicy(TabDragPolicy value) { tabDragPolicy = value; }

    public final ObservableList<Tab> getTabs() { return tabs; }
    public final SingleSelectionModel<Tab> getSelectionModel() { return selection; }
    public final ObjectProperty<TabClosingPolicy> tabClosingPolicyProperty() { return web_tabClosingPolicy; }
    public final TabClosingPolicy getTabClosingPolicy() { return web_tabClosingPolicy.get(); }
    public final void setTabClosingPolicy(TabClosingPolicy value) { web_tabClosingPolicy.set(value); }

    /** A tab's graphic belongs to this pane. */
    public void web_keep(Node graphic) { web_hold(graphic); }
    public void web_letGoOf(Node graphic) { web_letGo(graphic); }
}
