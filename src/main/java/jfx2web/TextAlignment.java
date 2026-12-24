package jfx2web;

public enum TextAlignment {
    LEFT("left", "start"), CENTER("center", "middle"), RIGHT("right", "end"), JUSTIFY("justify", "start");

    /** The CSS text-align, and the svg text-anchor. */
    public final String css, anchor;

    TextAlignment(String css, String anchor) {
        this.css = css;
        this.anchor = anchor;
    }
}
