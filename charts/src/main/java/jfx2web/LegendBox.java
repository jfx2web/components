package jfx2web;

import java.util.List;
import org.teavm.jso.JSObject;

/** JavaFX's legend: a tile pane, gaps of 5 and padding of 6, one tile per series, in rows or in one column. */
public final class LegendBox {
    private static final int GAP = 5, PADDING = 6;
    final List<LegendItem> items;
    public double tileWidth, tileHeight, width, height;
    int columns;

    public LegendBox(List<LegendItem> items, boolean vertical, double available) {
        this.items = items;
        if (items.isEmpty()) return;
        for (var item : items) {
            tileWidth = Math.max(tileWidth, Math.ceil(item.symbolWidth() + 4 + Draw.width(item.text(), 12)));
            tileHeight = Math.max(tileHeight, Math.max(item.symbolHeight(), Draw.TEXT));
        }
        var n = items.size();
        var fit = vertical ? 1 : (int) Math.max(1, Math.min(n, Math.floor((available - 2 * PADDING + GAP) / (tileWidth + GAP))));
        var rows = (n + fit - 1) / fit;
        columns = (n + rows - 1) / rows;
        width = columns * (tileWidth + GAP) - GAP + 2 * PADDING;
        height = rows * (tileHeight + GAP) - GAP + 2 * PADDING;
    }

    public void draw(JSObject parent, double x, double y) {
        var legend = Draw.box(parent, "chart-legend", x, y, width, height);
        for (var i = 0; i < items.size(); i++) {
            var item = items.get(i);
            var tile = Draw.box(legend, "chart-legend-item", PADDING + i % columns * (tileWidth + GAP), PADDING + i / columns * (tileHeight + GAP), tileWidth, tileHeight);
            var symbol = Draw.box(tile, "chart-legend-item-symbol " + item.classes(), 0, Math.round((tileHeight - item.symbolHeight()) / 2));
            Dom.style(symbol, "box-sizing", "content-box");
            var text = Gfx.html(tile, "span");
            Gfx.set(text, "style", "position:absolute;white-space:nowrap;left:" + (item.symbolWidth() + 4) + "px;top:0;line-height:" + tileHeight + "px");
            Gfx.content(text, item.text());
        }
    }
}
