package jfx2web;

/** When a {@link ScrollPane} shows a scroll bar. */
public enum ScrollBarPolicy {
    NEVER("hidden"), ALWAYS("scroll"), AS_NEEDED("auto");

    final String css;

    ScrollBarPolicy(String css) { this.css = css; }
}
