package jfx2web;

/**
 * How a layout pane sizes a child, by JavaFX's rule: a child whose maximum size is not limited grows to the room it is
 * given, whatever its preferred size; one with a limit keeps its size and sits where the alignment says.
 */
final class Cells {
    private Cells() {}

    static boolean wide(Node child) { return child.fillsWidth() && !(child instanceof Region r && limited(r.getMaxWidth())); }
    static boolean high(Node child) { return child.fillsHeight() && !(child instanceof Region r && limited(r.getMaxHeight())); }

    private static boolean limited(double max) { return max != Region.USE_COMPUTED_SIZE && max != Double.MAX_VALUE; }

    /** In a cell of a CSS grid. */
    static void align(Parent pane, Node child, String horizontal, String vertical) {
        pane.set(child, "justify-self", wide(child) ? "stretch" : horizontal);
        pane.set(child, "align-self", high(child) ? "stretch" : vertical);
        grow(pane, child, wide(child), high(child));
    }

    /** A preferred size is a CSS width or height, which stretching does not change: the room given wins over it. */
    static void grow(Parent pane, Node child, boolean wide, boolean high) {
        var chart = child instanceof Chart;
        var region = child instanceof Region r ? r : null;
        pane.set(child, "min-width", wide && (chart || region != null && region.getPrefWidth() != Region.USE_COMPUTED_SIZE) ? "100%" : null);
        pane.set(child, "min-height", high && (chart || region != null && region.getPrefHeight() != Region.USE_COMPUTED_SIZE) ? "100%" : null);
    }
}
