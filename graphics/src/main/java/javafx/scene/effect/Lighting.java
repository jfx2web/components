package javafx.scene.effect;

import jfx2web.SvgFilter;

import javafx.beans.InvalidationListener;
import javafx.beans.property.*;

/**
 * Light on the node's surface, raised from its blurred outline: JavaFX's Phong lighting as SVG's lighting filters.
 * Changes of the light's own numbers are followed.
 */
public class Lighting extends Effect {
    final ObjectProperty<Light> light = new SimpleObjectProperty<>(this, "light", new Light.Distant());
    final DoubleProperty diffuseConstant = new SimpleDoubleProperty(this, "diffuseConstant", 1), specularConstant = new SimpleDoubleProperty(this, "specularConstant", 0.3);
    final DoubleProperty specularExponent = new SimpleDoubleProperty(this, "specularExponent", 20), surfaceScale = new SimpleDoubleProperty(this, "surfaceScale", 1.5);
    private final IntegerProperty lit = new SimpleIntegerProperty();
    private final InvalidationListener moved = o -> lit.set(lit.get() + 1);
    private final SvgFilter svg = new SvgFilter();

    public Lighting() {
        light.addListener((o, was, now) -> {
            if (was != null) for (var p : was.web_parts()) p.removeListener(moved);
            if (now != null) for (var p : now.web_parts()) p.addListener(moved);
        });
        for (var p : getLight().web_parts()) p.addListener(moved);
        web_follow(light, lit, diffuseConstant, specularConstant, specularExponent, surfaceScale);
    }

    public Lighting(Light light) {
        this();
        setLight(light);
    }

    @Override
    protected String web_own() {
        lit.get();
        var l = getLight() == null ? new Light.Distant() : getLight();
        var f = svg.make(false);
        SvgFilter.primitive(f, "feGaussianBlur", "in", "SourceAlpha", "stdDeviation", "" + web_sigma(10), "result", "bump");
        l.web_into(SvgFilter.primitive(f, "feDiffuseLighting", "in", "bump", "surfaceScale", "" + getSurfaceScale(), "diffuseConstant", "" + getDiffuseConstant(),
            "lighting-color", l.getColor().web_css(), "result", "diffuse"));
        SvgFilter.primitive(f, "feComposite", "in", "SourceGraphic", "in2", "diffuse", "operator", "arithmetic", "k1", "1", "result", "shaded");
        l.web_into(SvgFilter.primitive(f, "feSpecularLighting", "in", "bump", "surfaceScale", "" + getSurfaceScale(), "specularConstant", "" + getSpecularConstant(),
            "specularExponent", "" + getSpecularExponent(), "lighting-color", l.getColor().web_css(), "result", "shine"));
        SvgFilter.primitive(f, "feComposite", "in", "shine", "in2", "SourceAlpha", "operator", "in", "result", "gloss");
        SvgFilter.primitive(f, "feComposite", "in", "gloss", "in2", "shaded", "operator", "over");
        return web_filter(svg.url());
    }

    public final ObjectProperty<Light> lightProperty() { return light; }
    public final Light getLight() { return light.get(); }
    public final void setLight(Light v) { light.set(v); }
    public final DoubleProperty diffuseConstantProperty() { return diffuseConstant; }
    public final double getDiffuseConstant() { return diffuseConstant.get(); }
    public final void setDiffuseConstant(double v) { diffuseConstant.set(v); }
    public final DoubleProperty specularConstantProperty() { return specularConstant; }
    public final double getSpecularConstant() { return specularConstant.get(); }
    public final void setSpecularConstant(double v) { specularConstant.set(v); }
    public final DoubleProperty specularExponentProperty() { return specularExponent; }
    public final double getSpecularExponent() { return specularExponent.get(); }
    public final void setSpecularExponent(double v) { specularExponent.set(v); }
    public final DoubleProperty surfaceScaleProperty() { return surfaceScale; }
    public final double getSurfaceScale() { return surfaceScale.get(); }
    public final void setSurfaceScale(double v) { surfaceScale.set(v); }
    public final ObjectProperty<Effect> contentInputProperty() { return web_input; }
    public final Effect getContentInput() { return web_input.get(); }
    public final void setContentInput(Effect v) { web_input.set(v); }
}
