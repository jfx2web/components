package luvsfx;

/** One step of a ladder: this colour at this brightness (0 to 1). */
public record Step(Rgba color, double at) {}
