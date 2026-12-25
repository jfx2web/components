package javafx.scene.control;

import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import java.util.IdentityHashMap;
import java.util.Map;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.AccordionCss;

/** TitledPanes of which at most one is expanded. */
public class Accordion extends Control {
    final ObservableList<TitledPane> panes = FXCollections.observableArrayList();
    final ObjectProperty<TitledPane> expandedPane = new SimpleObjectProperty<>(this, "expandedPane");
    private final Map<TitledPane, ChangeListener<Boolean>> watched = new IdentityHashMap<>();

    public Accordion(TitledPane... panes) {
        getStyleClass().add("accordion");
        Theme.needs("accordion", AccordionCss::rules);
        expandedPane.addListener((o, was, now) -> {
            if (was != null) was.setExpanded(false);
            if (now != null) now.setExpanded(true);
        });
        this.panes.addListener((ListChangeListener<TitledPane>) c -> rebuild());
        this.panes.addAll(panes);
    }

    private void rebuild() {
        watched.entrySet().removeIf(entry -> {
            if (panes.contains(entry.getKey())) return false;
            entry.getKey().expanded.removeListener(entry.getValue());
            entry.getKey().getStyleClass().remove("first-titled-pane");
            if (getExpandedPane() == entry.getKey()) setExpandedPane(null);
            return true;
        });
        for (var pane : panes) {
            pane.getStyleClass().remove("first-titled-pane");
            if (watched.containsKey(pane)) continue;
            ChangeListener<Boolean> listener = (o, was, now) -> {
                if (now) setExpandedPane(pane);
                else if (getExpandedPane() == pane) setExpandedPane(null);
            };
            watched.put(pane, listener);
            if (getExpandedPane() != pane) pane.setExpanded(false);
            pane.expanded.addListener(listener);
        }
        if (!panes.isEmpty()) panes.get(0).getStyleClass().add("first-titled-pane");
        web_sync(getChildren(), panes);
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() { return div(styleAttr("flex-direction:column"), web_childrenFragment()); }

    public final ObservableList<TitledPane> getPanes() { return panes; }
    public final ObjectProperty<TitledPane> expandedPaneProperty() { return expandedPane; }
    public final TitledPane getExpandedPane() { return expandedPane.get(); }
    public final void setExpandedPane(TitledPane value) { expandedPane.set(value); }
}
