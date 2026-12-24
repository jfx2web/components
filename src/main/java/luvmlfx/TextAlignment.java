package luvmlfx;

public enum TextAlignment {
    LEFT("left", "start"), CENTER("center", "middle"), RIGHT("right", "end"), JUSTIFY("justify", "start");

    final String css, anchor;

    TextAlignment(String css, String anchor) {
        this.css = css;
        this.anchor = anchor;
    }
}
