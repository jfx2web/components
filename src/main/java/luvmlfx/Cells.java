package luvmlfx;

/** A child in a CSS grid cell: a resizable child fills it, as JavaFX resizes it, another one sits where the alignment says. */
final class Cells {
    private Cells() {}

    static void align(Parent pane, Node child, String horizontal, String vertical) {
        pane.set(child, "justify-self", child.fillsWidth() ? "stretch" : horizontal);
        pane.set(child, "align-self", child.fillsHeight() ? "stretch" : vertical);
    }
}
