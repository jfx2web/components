package luvsfx;

/** What a background or a text is painted with: a colour, a looked-up colour, or a gradient. Knows its JavaFX and its web text. */
public interface Paint {
    String fx();
    String web(Palette p);

    default boolean gradient() { return false; }

    /** As a CSS image, so that it can be one of several background layers. */
    default String image(Palette p) { return gradient() ? web(p) : "linear-gradient(" + web(p) + ", " + web(p) + ")"; }
}
