package jfx2web;

/** One entry of a chart's legend: the style classes of its symbol, and its text. */
public record LegendItem(String classes, String text) {
    double symbolWidth() {
        if (has("bar-legend-symbol") || has("bubble-legend-symbol") || has("pie-legend-symbol")) return 16;
        return has("area-legend-symbol") ? 12 : 10;
    }

    double symbolHeight() { return has("chart-symbol") && (has("default-color2") || has("default-color7")) ? 14 : symbolWidth(); }

    private boolean has(String word) { return (" " + classes + " ").contains(" " + word + " "); }
}
