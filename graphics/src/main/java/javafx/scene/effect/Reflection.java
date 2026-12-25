package javafx.scene.effect;

import javafx.beans.property.*;

/** A mirrored copy below the node, fading from topOpacity to bottomOpacity over a fraction of its height: -webkit-box-reflect. */
public class Reflection extends Effect {
    final DoubleProperty topOffset = new SimpleDoubleProperty(this, "topOffset"), topOpacity = new SimpleDoubleProperty(this, "topOpacity", 0.5);
    final DoubleProperty bottomOpacity = new SimpleDoubleProperty(this, "bottomOpacity"), fraction = new SimpleDoubleProperty(this, "fraction", 0.75);

    public Reflection() { web_follow(topOffset, topOpacity, bottomOpacity, fraction); }

    public Reflection(double topOffset, double fraction, double topOpacity, double bottomOpacity) {
        this();
        setTopOffset(topOffset);
        setFraction(fraction);
        setTopOpacity(topOpacity);
        setBottomOpacity(bottomOpacity);
    }

    @Override public double web_below(double height) { return getTopOffset() + height * getFraction(); }

    @Override
    protected String web_own() {
        // the mask is mirrored with the copy: the node's bottom is the reflection's top
        var from = Math.round((1 - getFraction()) * 1000) / 10.0;
        var reflect = "below " + getTopOffset() + "px linear-gradient(transparent " + from + "%, rgba(255,255,255," + getBottomOpacity() + ") " + from
            + "%, rgba(255,255,255," + getTopOpacity() + "))";
        return "\n" + reflect + "\n" + getTopOffset() + "," + getFraction() + "\n";
    }

    public final DoubleProperty topOffsetProperty() { return topOffset; }
    public final double getTopOffset() { return topOffset.get(); }
    public final void setTopOffset(double v) { topOffset.set(v); }
    public final DoubleProperty topOpacityProperty() { return topOpacity; }
    public final double getTopOpacity() { return topOpacity.get(); }
    public final void setTopOpacity(double v) { topOpacity.set(v); }
    public final DoubleProperty bottomOpacityProperty() { return bottomOpacity; }
    public final double getBottomOpacity() { return bottomOpacity.get(); }
    public final void setBottomOpacity(double v) { bottomOpacity.set(v); }
    public final DoubleProperty fractionProperty() { return fraction; }
    public final double getFraction() { return fraction.get(); }
    public final void setFraction(double v) { fraction.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
