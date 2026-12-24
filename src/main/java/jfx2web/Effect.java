package jfx2web;

import javafx.beans.value.ObservableValue;

/** An effect as the browser's CSS filter (InnerShadow: an inset box shadow). Colours are web CSS colours. */
public abstract class Effect {
    ObservableValue<String> css;

    Effect() { }

    /** JavaFX's radius as the blur the browser takes (a standard deviation). */
    static double sigma(double radius) { return Math.round(radius / 3 * 100) / 100.0; }
}
