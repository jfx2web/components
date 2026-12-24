package jfx2web;

/**
 * How a layout pane sizes a child, by JavaFX's rule: a child whose maximum size is not limited grows to the room it is
 * given, whatever its preferred size; one with a limit keeps its size and sits where the alignment says.
 */
final class Cells {
    private Cells() {}

    static boolean wide(Node child) { return child.fillsWidth() && !(child instanceof Region r && (limited(r.getMaxWidth()) || r.limitWidth < Double.MAX_VALUE)); }
    static boolean high(Node child) { return child.fillsHeight() && !(child instanceof Region r && (limited(r.getMaxHeight()) || r.limitHeight < Double.MAX_VALUE)); }

    private static String all(double margins) { return margins == 0 ? "100%" : "calc(100% - " + margins + "px)"; }

    private static boolean limited(double max) { return max != Region.USE_COMPUTED_SIZE && max != Double.MAX_VALUE; }

    /** In a cell of a CSS grid. */
    static void align(Parent pane, Node child, String horizontal, String vertical) {
        pane.set(child, "justify-self", wide(child) ? "stretch" : horizontal);
        pane.set(child, "align-self", high(child) ? "stretch" : vertical);
        grow(pane, child, wide(child), high(child));
        if (!(child instanceof Region r) || r.sizedByJava) return;
        var margin = child.at.margin;
        upTo(pane, child, "min-width", r.getMaxWidth(), r.getPrefWidth(), all(margin == null ? 0 : margin.getLeft() + margin.getRight()));
        upTo(pane, child, "min-height", r.getMaxHeight(), r.getPrefHeight(), all(margin == null ? 0 : margin.getTop() + margin.getBottom()));
    }

    /** A maximum size in numbers is what the child grows to where there is room. */
    private static void upTo(Parent pane, Node child, String property, double max, double pref, String room) {
        if (max > 0 && max < Double.MAX_VALUE && max > pref) pane.set(child, property, "min(" + max + "px," + room + ")");
    }

    /** A preferred size is a CSS width or height, which stretching does not change: the room given wins over it. */
    static void grow(Parent pane, Node child, boolean wide, boolean high) {
        var margin = child.at.margin;
        var across = all(margin == null ? 0 : margin.getLeft() + margin.getRight());
        var down = all(margin == null ? 0 : margin.getTop() + margin.getBottom());
        pane.set(child, "min-width", wide && child.ownWidth() ? across : null);
        pane.set(child, "min-height", high && child.ownHeight() ? down : null);
    }
}
