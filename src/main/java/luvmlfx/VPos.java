package luvmlfx;

/** Vertical place of a child in its cell. */
public enum VPos {
    TOP("flex-start"), CENTER("center"), BOTTOM("flex-end"), BASELINE("baseline");

    final String css;

    VPos(String css) { this.css = css; }
}
