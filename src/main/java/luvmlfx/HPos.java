package luvmlfx;

/** Horizontal place of a child in its cell. */
public enum HPos {
    LEFT("flex-start"), CENTER("center"), RIGHT("flex-end");

    final String css;

    HPos(String css) { this.css = css; }
}
