package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.beans.property.*;
import luvsfx.modena.ChartCss;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A chart: title, legend and content, laid out as JavaFX does from the size the page gives it (500 x 400 until set),
 * drawn again after a change of its data or properties. Charts do not animate.
 */
public abstract class Chart extends Control {
    final StringProperty title = observed(new SimpleStringProperty(this, "title"));
    final BooleanProperty legendVisible = observed(new SimpleBooleanProperty(this, "legendVisible", true));
    final ObjectProperty<Side> legendSide = observed(new SimpleObjectProperty<>(this, "legendSide", Side.BOTTOM));
    final ObjectProperty<Side> titleSide = observed(new SimpleObjectProperty<>(this, "titleSide", Side.TOP));
    /** Kept for code brought from JavaFX; nothing animates. */
    final BooleanProperty animated = new SimpleBooleanProperty(this, "animated", true);
    private JSObject host;
    private boolean pending;

    Chart() {
        getStyleClass().add("chart");
        Theme.needs("chart", ChartCss::rules);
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

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }

    abstract List<LegendItem> legendItems();

    /** Draws into the content box, inside its padding of 10, which begins at (10, 10). */
    abstract void content(JSObject box, double width, double height);

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("position:relative;overflow:hidden;width:500px;height:400px;min-width:0;min-height:0;box-sizing:border-box"), new OnAttach("chart", el -> {
            host = el;
            Gfx.observe(el, this::changed);
            changed();
        }));
    }

    private void drawNow() {
        pending = false;
        double width = Gfx.width(host), height = Gfx.height(host);
        if (width <= 0 || height <= 0) return;
        Dom.clear(host);
        double top = 5, left = 5, right = 5, bottom = 5;
        var name = title.get();
        if (name != null && !name.isEmpty()) {
            var tall = Draw.TITLE;
            var below = titleSide.get() == Side.BOTTOM;
            var box = Draw.box(host, "chart-title", left, below ? height - bottom - tall : top, width - left - right, tall);
            Gfx.content(box, name);
            Dom.style(box, "text-align", "center");
            Dom.style(box, "white-space", "nowrap");
            // JavaFX's baseline is a pixel above where the browser centres the line
            Dom.style(box, "line-height", tall - 2 + "px");
            if (below) bottom += tall;
            else top += tall;
        }
        var side = legendSide.get();
        var legend = new LegendBox(legendVisible.get() ? legendItems() : List.of(), side.isVertical(), width - left - right);
        if (!legend.items.isEmpty()) {
            double across = Math.round(left + (width - left - right - legend.width) / 2), down = Math.round(top + (height - top - bottom - legend.height) / 2);
            switch (side) {
                case TOP -> { legend.draw(host, across, top); top += legend.height; }
                case BOTTOM -> { legend.draw(host, across, height - bottom - legend.height); bottom += legend.height; }
                case LEFT -> { legend.draw(host, left, down); left += legend.width; }
                case RIGHT -> { legend.draw(host, width - right - legend.width, down); right += legend.width; }
            }
        }
        double inner = Math.max(0, width - left - right), tall = Math.max(0, height - top - bottom);
        content(Draw.box(host, "chart-content", left, top, inner, tall), Math.max(0, inner - 20), Math.max(0, tall - 20));
        decorate(host);
    }

    /** Pseudo-classes of the chart itself. */
    void decorate(JSObject chart) {}

    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }
    public final ObjectProperty<Side> titleSideProperty() { return titleSide; }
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
