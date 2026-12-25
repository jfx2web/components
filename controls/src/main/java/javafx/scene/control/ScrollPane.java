package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ScrollPaneCss;

/** A viewport that scrolls its content, with the browser's scroll bars. */
public class ScrollPane extends Control {
    final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    final BooleanProperty fitToWidth = new SimpleBooleanProperty(this, "fitToWidth");
    final BooleanProperty fitToHeight = new SimpleBooleanProperty(this, "fitToHeight");
    final ObjectProperty<ScrollBarPolicy> hbarPolicy = new SimpleObjectProperty<>(this, "hbarPolicy", ScrollBarPolicy.AS_NEEDED);
    final ObjectProperty<ScrollBarPolicy> vbarPolicy = new SimpleObjectProperty<>(this, "vbarPolicy", ScrollBarPolicy.AS_NEEDED);
    final Slot viewport;

    public ScrollPane() {
        getStyleClass().add("scroll-pane");
        Theme.needs("scroll-pane", ScrollPaneCss::rules);
        viewport = new Slot("viewport", styleAttr("flex:1;min-width:0;min-height:0"),
            Bind.style("overflow-x", hbarPolicy.map(p -> p.css)), Bind.style("overflow-y", vbarPolicy.map(p -> p.css)),
            Bind.style("grid-template-columns", fitToWidth.map(f -> f ? "minmax(min-content,1fr)" : "max-content")),
            Bind.style("grid-template-rows", fitToHeight.map(f -> f ? "minmax(min-content,1fr)" : "max-content")))
            .display("grid").placing((slot, child) -> {
                slot.web_set(child, "justify-self", isFitToWidth() && child.web_fillsWidth() ? "stretch" : "start");
                slot.web_set(child, "align-self", isFitToHeight() && child.web_fillsHeight() ? "stretch" : "start");
            });
        content.addListener((o, was, now) -> viewport.show(now));
        fitToWidth.addListener((o, was, now) -> viewport.relayout());
        fitToHeight.addListener((o, was, now) -> viewport.relayout());
        getChildren().add(viewport);
    }

    public ScrollPane(Node content) {
        this();
        setContent(content);
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() { return div(styleAttr("flex-direction:column;min-width:0;min-height:0"), web_childrenFragment()); }

    public final ObjectProperty<Node> contentProperty() { return content; }
    public final Node getContent() { return content.get(); }
    public final void setContent(Node value) { content.set(value); }
    public final BooleanProperty fitToWidthProperty() { return fitToWidth; }
    public final boolean isFitToWidth() { return fitToWidth.get(); }
    public final void setFitToWidth(boolean value) { fitToWidth.set(value); }
    public final BooleanProperty fitToHeightProperty() { return fitToHeight; }
    public final boolean isFitToHeight() { return fitToHeight.get(); }
    public final void setFitToHeight(boolean value) { fitToHeight.set(value); }
    public final ObjectProperty<ScrollBarPolicy> hbarPolicyProperty() { return hbarPolicy; }
    public final ScrollBarPolicy getHbarPolicy() { return hbarPolicy.get(); }
    public final void setHbarPolicy(ScrollBarPolicy value) { hbarPolicy.set(value); }
    public final ObjectProperty<ScrollBarPolicy> vbarPolicyProperty() { return vbarPolicy; }
    public final ScrollBarPolicy getVbarPolicy() { return vbarPolicy.get(); }
    public final void setVbarPolicy(ScrollBarPolicy value) { vbarPolicy.set(value); }

    /** When a {@link ScrollPane} shows a scroll bar. */
    public static enum ScrollBarPolicy {
        NEVER("hidden"), ALWAYS("scroll"), AS_NEEDED("auto");

        final String css;

        ScrollBarPolicy(String css) { this.css = css; }
    }
}
