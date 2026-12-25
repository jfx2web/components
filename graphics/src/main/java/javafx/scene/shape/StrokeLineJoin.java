package javafx.scene.shape;

public enum StrokeLineJoin {
    MITER("miter"), BEVEL("bevel"), ROUND("round");

    public final String web_css;

    StrokeLineJoin(String css) { this.web_css = css; }
}
