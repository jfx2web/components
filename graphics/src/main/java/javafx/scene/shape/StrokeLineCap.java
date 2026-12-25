package javafx.scene.shape;

public enum StrokeLineCap {
    SQUARE("square"), BUTT("butt"), ROUND("round");

    public final String web_css;

    StrokeLineCap(String css) { this.web_css = css; }
}
