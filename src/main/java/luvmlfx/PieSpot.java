package luvmlfx;

/** A pie label while it is laid out: its slice's angle and size, its line from the slice's edge, where it begins (on the baseline) and how wide it is. */
final class PieSpot {
    double angle, size, sproutX, sproutY, textX, textY, startX, startY, endX, endY, width;
    boolean shown = true;
}
