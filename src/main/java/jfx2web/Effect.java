package jfx2web;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;

/**
 * An effect as the browser draws it: CSS filters (SVG filters where CSS has no such function), a box reflection, a
 * perspective. {@code css} is four lines: filter, -webkit-box-reflect, reflected part, the four corners. An effect's input
 * is drawn first, so filters chain.
 */
public abstract class Effect {
    protected static final String NONE = "\n\n\n";

    ObservableValue<String> css;
    protected final ObjectProperty<Effect> input = new SimpleObjectProperty<>(this, "input");
    private ObservableValue<String> below;

    protected Effect() { }

    /** Called by each effect's constructor with the properties its look depends on. */
    protected final void follow(Observable... properties) {
        below = input.flatMap(e -> e.css).orElse(NONE);
        var all = new Observable[properties.length + 1];
        System.arraycopy(properties, 0, all, 0, properties.length);
        all[properties.length] = below;
        css = Bindings.createStringBinding(() -> join(below.getValue(), own()), all);
    }

    /** How far it reaches below a node of this height, which a group counts as part of the node (a reflection; the rim of a blur or shadow does not count here). */
    protected double below(double height) { return 0; }

    /** This effect's four lines. */
    protected abstract String own();

    /** The four lines of an effect that is one CSS filter. */
    protected static String filter(String value) { return value + NONE; }

    private static String join(String first, String then) {
        String[] a = first.split("\n", -1), b = then.split("\n", -1);
        var filter = a[0].isEmpty() ? b[0] : b[0].isEmpty() ? a[0] : a[0] + " " + b[0];
        var out = filter;
        for (var i = 1; i < 4; i++) out += "\n" + (b[i].isEmpty() ? a[i] : b[i]);
        return out;
    }

    /** JavaFX's radius as the blur the browser takes (a standard deviation). */
    protected static double sigma(double radius) { return Math.round(radius / 3 * 100) / 100.0; }
}
