package javafx.scene.effect;

import javafx.beans.property.*;

/** Hue, saturation, brightness and contrast, each -1 to 1, as the nearest CSS filters (the arithmetic differs from JavaFX's). */
public class ColorAdjust extends Effect {
    final DoubleProperty hue = new SimpleDoubleProperty(this, "hue");
    final DoubleProperty saturation = new SimpleDoubleProperty(this, "saturation");
    final DoubleProperty brightness = new SimpleDoubleProperty(this, "brightness");
    final DoubleProperty contrast = new SimpleDoubleProperty(this, "contrast");

    public ColorAdjust() { web_follow(hue, saturation, brightness, contrast); }

    public ColorAdjust(double hue, double saturation, double brightness, double contrast) {
        this();
        setHue(hue);
        setSaturation(saturation);
        setBrightness(brightness);
        setContrast(contrast);
    }

    @Override
    protected String web_own() {
        return web_filter("hue-rotate(" + getHue() * 180 + "deg) saturate(" + (1 + getSaturation()) + ") brightness(" + (1 + getBrightness()) + ") contrast("
            + (1 + getContrast()) + ")");
    }

    public final DoubleProperty hueProperty() { return hue; }
    public final double getHue() { return hue.get(); }
    public final void setHue(double v) { hue.set(v); }
    public final DoubleProperty saturationProperty() { return saturation; }
    public final double getSaturation() { return saturation.get(); }
    public final void setSaturation(double v) { saturation.set(v); }
    public final DoubleProperty brightnessProperty() { return brightness; }
    public final double getBrightness() { return brightness.get(); }
    public final void setBrightness(double v) { brightness.set(v); }
    public final DoubleProperty contrastProperty() { return contrast; }
    public final double getContrast() { return contrast.get(); }
    public final void setContrast(double v) { contrast.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
