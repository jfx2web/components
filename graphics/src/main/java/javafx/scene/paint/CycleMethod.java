package javafx.scene.paint;

/** What a gradient does past its ends. */
public enum CycleMethod {
    NO_CYCLE("pad"), REFLECT("reflect"), REPEAT("repeat");

    public final String web_svg;

    CycleMethod(String svg) { this.web_svg = svg; }
}
