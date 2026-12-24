package luvsfx;

/** One colour of a gradient, at a share of its length (0 to 1), or -1 for evenly spread. */
public record Stop(Paint paint, double at) {}
