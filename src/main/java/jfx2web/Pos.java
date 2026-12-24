package jfx2web;

/** Where a box puts its children: vertical part first (TOP, CENTER, BOTTOM, BASELINE), horizontal second (LEFT, CENTER, RIGHT). */
public enum Pos {
    TOP_LEFT("flex-start", "flex-start"), TOP_CENTER("flex-start", "center"), TOP_RIGHT("flex-start", "flex-end"),
    CENTER_LEFT("center", "flex-start"), CENTER("center", "center"), CENTER_RIGHT("center", "flex-end"),
    BOTTOM_LEFT("flex-end", "flex-start"), BOTTOM_CENTER("flex-end", "center"), BOTTOM_RIGHT("flex-end", "flex-end"),
    BASELINE_LEFT("baseline", "flex-start"), BASELINE_CENTER("baseline", "center"), BASELINE_RIGHT("baseline", "flex-end");

    /** Each part as a CSS flex box says it: flex-start, center, flex-end, baseline. */
    public final String vertical, horizontal;

    Pos(String vertical, String horizontal) {
        this.vertical = vertical;
        this.horizontal = horizontal;
    }
}
