package jfx2web;

/** What a child asks of the pane it is in: JavaFX's static setters (GridPane.setColumnIndex and the like) write here. */
final class Constraints {
    Insets margin;
    Pos alignment;
    int column, row, columnSpan = 1, rowSpan = 1;
    Priority hgrow, vgrow;
    HPos halignment;
    VPos valignment;
    Double top, right, bottom, left;
}
