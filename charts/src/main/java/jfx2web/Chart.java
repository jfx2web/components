package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.beans.property.*;
import jfx2web.modena.ChartCss;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A chart: title, legend and content, laid out as JavaFX does from the size the page gives it (500 x 400 until set).
 * Title, axes and lines are drawn again after a change; the values are nodes of {@link #layer}, which stay.
 */
public abstract class Chart extends Control {
    final StringProperty title = observed(new SimpleStringProperty(this, "title"));
    final BooleanProperty legendVisible = observed(new SimpleBooleanProperty(this, "legendVisible", true));
    final ObjectProperty<Side> legendSide = observed(new SimpleObjectProperty<>(this, "legendSide", Side.BOTTOM));
    final ObjectProperty<Side> titleSide = observed(new SimpleObjectProperty<>(this, "titleSide", Side.TOP));
    final BooleanProperty animated = new SimpleBooleanProperty(this, "animated", true);
    /** Holds the nodes of the values: bars, symbols, lines, slices. */
    final ChartLayer layer = new ChartLayer();
    private Node legend;
    private JSObject host, chrome, area;
    /** Where subclasses draw under and over the values, inside the content box. */
    JSObject under, over;
    private boolean pending, drawn;

    public Chart() {
        getStyleClass().add("chart");
        Theme.needs("chart", ChartCss::rules);
        hold(layer);
    }

    final <P extends javafx.beans.Observable> P observed(P property) {
        property.addListener(o -> changed());
        return property;
    }

    /** Draws again, once, after the changes of this turn. */
    final void changed() {
        if (host == null || pending) return;
        pending = true;
        Gfx.later(this::drawNow);
    }

    protected final void requestChartLayout() { changed(); }

    /** As in JavaFX: only a chart that has been shown animates its changes. */
    protected final boolean shouldAnimate() { return animated.get() && drawn; }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected boolean ownWidth() { return true; }
    @Override protected boolean ownHeight() { return true; }
    @Override protected List<? extends Node> inside() { return List.of(layer); }

    List<LegendItem> legendItems() { return List.of(); }

    /** Draws into {@link #under} and {@link #over} and lays the layer's nodes out; the content begins at (10, 10). */
    abstract void content(double width, double height);

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("position:relative;overflow:hidden;width:500px;height:400px;min-width:0;min-height:0;box-sizing:border-box"), Bind.element("chart", el -> {
            host = el;
            chrome = group(el);
            area = Draw.box(el, "chart-content", 0, 0, 0, 0);
            under = group(area);
            Dom.append(area, Live.create(layer));
            over = group(area);
            Gfx.observe(el, this::changed);
            changed();
        }));
    }

    /** An element without size or place of its own: what it holds is placed as in its parent, and nothing is covered. */
    private static JSObject group(JSObject parent) {
        var group = Gfx.html(parent, "div");
        Gfx.set(group, "style", "position:absolute;left:0;top:0;width:0;height:0");
        return group;
    }

    private void drawNow() {
        pending = false;
        double width = Gfx.width(host), height = Gfx.height(host);
        if (width <= 0 || height <= 0) return;
        Dom.clear(chrome);
        Dom.clear(under);
        Dom.clear(over);
        double top = 5, left = 5, right = 5, bottom = 5;
        var name = title.get();
        if (name != null && !name.isEmpty()) {
            var tall = Draw.TITLE;
            var side = titleSide.get();
            var below = side == Side.BOTTOM;
            var box = Draw.box(chrome, "chart-title", left, below ? height - bottom - tall : top, width - left - right, tall);
            Gfx.content(box, name);
            Dom.style(box, "text-align", "center");
            Dom.style(box, "white-space", "nowrap");
            // JavaFX's baseline is a pixel above where the browser centres the line
            Dom.style(box, "line-height", tall - 2 + "px");
            if (below) bottom += tall;
            else top += tall;
        }
        var side = legendSide.get();
        var key = legendVisible.get() ? legend : null;
        var box = new LegendBox(legendVisible.get() && legend == null ? legendItems() : List.of(), side.isVertical(), width - left - right);
        double keyWidth = box.width, keyHeight = box.height;
        if (key != null) {
            var el = Live.create(key);
            Dom.append(chrome, el);
            Dom.style(el, "position", "absolute");
            keyWidth = Gfx.width(el);
            keyHeight = Gfx.height(el);
        }
        if (keyWidth > 0) {
            double across = Math.round(left + (width - left - right - keyWidth) / 2), down = Math.round(top + (height - top - bottom - keyHeight) / 2);
            double x = across, y = down;
            switch (side) {
                case TOP -> { y = top; top += keyHeight; }
                case BOTTOM -> { y = height - bottom - keyHeight; bottom += keyHeight; }
                case LEFT -> { x = left; left += keyWidth; }
                case RIGHT -> { x = width - right - keyWidth; right += keyWidth; }
            }
            if (key != null) key.relocate(x, y);
            if (key != null) place(key.element(), x, y);
            else box.draw(chrome, x, y);
        }
        double inner = Math.max(0, width - left - right), tall = Math.max(0, height - top - bottom);
        place(area, left, top);
        Dom.style(area, "width", inner + "px");
        Dom.style(area, "height", tall + "px");
        content(Math.max(0, inner - 20), Math.max(0, tall - 20));
        drawn = true;
        decorate(host);
    }

    private static void place(JSObject el, double x, double y) {
        Dom.style(el, "left", x + "px");
        Dom.style(el, "top", y + "px");
    }

    /** Puts the layer at this place inside the content box. */
    final void placeLayer(double x, double y, double width, double height) {
        var el = layer.element();
        place(el, x, y);
        Dom.style(el, "width", width + "px");
        Dom.style(el, "height", height + "px");
    }

    /** Pseudo-classes of the chart itself. */
    void decorate(JSObject chart) {}

    /** A legend of one's own, shown instead of the chart's; null for the chart's. */
    protected final Node getLegend() { return legend; }
    protected final void setLegend(Node value) { legend = value; changed(); }

    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }
    public final ObjectProperty<Side> titleSideProperty() { return titleSide; }
    public final Side getTitleSide() { return titleSide.get(); }
    public final void setTitleSide(Side value) { titleSide.set(value); }
    public final BooleanProperty legendVisibleProperty() { return legendVisible; }
    public final boolean isLegendVisible() { return legendVisible.get(); }
    public final void setLegendVisible(boolean value) { legendVisible.set(value); }
    public final ObjectProperty<Side> legendSideProperty() { return legendSide; }
    public final Side getLegendSide() { return legendSide.get(); }
    public final void setLegendSide(Side value) { legendSide.set(value); }
    public final BooleanProperty animatedProperty() { return animated; }
    public final boolean getAnimated() { return animated.get(); }
    public final void setAnimated(boolean value) { animated.set(value); }
}
