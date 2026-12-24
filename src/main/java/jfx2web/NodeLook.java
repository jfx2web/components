package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import org.teavm.jso.JSObject;

/** Opacity, transforms, style, effect, cursor and user data. Each property is made when it is first asked for. */
public abstract class NodeLook extends NodeBase {
    private DoubleProperty opacity, rotate, scaleX, scaleY, translateX, translateY;
    DoubleProperty layoutX, layoutY;
    private StringProperty style;
    private ObjectProperty<Effect> effect;
    private ObjectProperty<Cursor> cursor;
    private ObservableMap<Object, Object> properties;
    private Object userData;

    NodeLook() { }

    // egraphics >>> getTransforms (Transforms.java). Everything between the arrows except the transforms is a stand-in for
    // core's NodeMore (blend mode, clip): drop the stand-in when merging, keep the transforms.
    private Transforms transforms;

    public final javafx.collections.ObservableList<Transform> getTransforms() {
        if (transforms == null) transforms = new Transforms(self());
        return transforms.list;
    }

    final java.util.List<Transform> transformsOrNone() { return transforms == null ? null : transforms.list; }
    final void retransform() { if (transforms != null) transforms.apply(); }

    // stand-in from here
    private ObjectProperty<BlendMode> blendMode;
    private ObjectProperty<Node> clip;
    private javafx.beans.InvalidationListener reclip;

    public final ObjectProperty<BlendMode> blendModeProperty() {
        if (blendMode == null) {
            blendMode = new SimpleObjectProperty<>(this, "blendMode");
            mirror(blendMode, null, (el, v) -> Dom.style(el, "mix-blend-mode", v == null ? null : v.css));
        }
        return blendMode;
    }

    public final void setBlendMode(BlendMode value) { blendModeProperty().set(value); }

    public final ObjectProperty<Node> clipProperty() {
        if (clip == null) {
            clip = new SimpleObjectProperty<>(this, "clip");
            reclip = o -> { if (element != null) applyClip(element); };
            clip.addListener((o, was, now) -> {
                if (was != null) Clips.watch(was, reclip, false);
                if (now != null) Clips.watch(now, reclip, true);
                reclip.invalidated(o);
            });
            whenShown(this::applyClip);
        }
        return clip;
    }

    private void applyClip(JSObject el) {
        var g = self() instanceof Graphic own ? own : null;
        Dom.style(el, "clip-path", clip.get() == null ? null : Clips.css(clip.get(), g == null ? 0 : g.originX, g == null ? 0 : g.originY));
    }

    public final Node getClip() { return clip == null ? null : clip.get(); }
    public final void setClip(Node value) { clipProperty().set(value); }
    // egraphics <<<

    private DoubleProperty number(String name, double initial) { return new SimpleDoubleProperty(this, name, initial); }

    public final DoubleProperty opacityProperty() {
        if (opacity == null) {
            opacity = number("opacity", 1);
            mirror(opacity, 1.0, (el, v) -> Dom.style(el, "opacity", String.valueOf(v.doubleValue())));
        }
        return opacity;
    }

    public final DoubleProperty rotateProperty() {
        if (rotate == null) {
            rotate = number("rotate", 0);
            mirror(rotate, 0.0, (el, v) -> transform(el, "rotate", v.doubleValue() + "deg"));
        }
        return rotate;
    }

    public final DoubleProperty scaleXProperty() {
        if (scaleX == null) scaleX = scale("scaleX");
        return scaleX;
    }

    public final DoubleProperty scaleYProperty() {
        if (scaleY == null) scaleY = scale("scaleY");
        return scaleY;
    }

    private DoubleProperty scale(String name) {
        var p = number(name, 1);
        mirror(p, 1.0, (el, v) -> transform(el, "scale", getScaleX() + " " + getScaleY()));
        return p;
    }

    public final DoubleProperty translateXProperty() {
        if (translateX == null) translateX = translate("translateX");
        return translateX;
    }

    public final DoubleProperty translateYProperty() {
        if (translateY == null) translateY = translate("translateY");
        return translateY;
    }

    private DoubleProperty translate(String name) {
        var p = number(name, 0);
        mirror(p, 0.0, (el, v) -> transform(el, "translate", getTranslateX() + "px " + getTranslateY() + "px"));
        return p;
    }

    /** CSS applies translate, rotate and scale in JavaFX's order, about the centre; an inline element cannot be transformed. */
    private static void transform(JSObject el, String property, String value) {
        Js.blockIfInline(el);
        Dom.style(el, property, value);
    }

    /** layoutX and layoutY place a child of a plain {@link Pane}; layout panes decide the place themselves, as in JavaFX. */
    public final DoubleProperty layoutXProperty() {
        if (layoutX == null) layoutX = layout("layoutX");
        return layoutX;
    }

    public final DoubleProperty layoutYProperty() {
        if (layoutY == null) layoutY = layout("layoutY");
        return layoutY;
    }

    private DoubleProperty layout(String name) {
        var p = number(name, 0);
        p.addListener((o, was, now) -> self().constrained());
        return p;
    }

    /** Plain web CSS declarations ({@code "color: red; padding: 4px"}). JavaFX's -fx- properties are refused. */
    public final StringProperty styleProperty() {
        if (style == null) {
            style = new SimpleStringProperty(this, "style", "");
            mirror(style, "", (el, v) -> Js.inlineStyle(el, checked(v)));
        }
        return style;
    }

    private static String checked(String css) {
        if (css == null) return "";
        for (var declaration : css.split(";"))
            if (declaration.strip().startsWith("-fx-"))
                throw new IllegalArgumentException("setStyle takes web CSS here, not JavaFX CSS: " + declaration.strip());
        return css;
    }

    public final ObjectProperty<Effect> effectProperty() {
        if (effect == null) {
            effect = new SimpleObjectProperty<>(this, "effect");
            mirror(effect.flatMap(e -> e.css), null, (el, v) -> Js.effect(el, v));
        }
        return effect;
    }

    public final ObjectProperty<Cursor> cursorProperty() {
        if (cursor == null) {
            cursor = new SimpleObjectProperty<>(this, "cursor");
            mirror(cursor, null, (el, v) -> Dom.style(el, "cursor", v == null ? null : v.css));
        }
        return cursor;
    }

    public final ObservableMap<Object, Object> getProperties() {
        if (properties == null) properties = FXCollections.observableHashMap();
        return properties;
    }

    public boolean hasProperties() { return properties != null && !properties.isEmpty(); }
    public Object getUserData() { return userData; }
    public void setUserData(Object value) { userData = value; }

    public final double getOpacity() { return opacity == null ? 1 : opacity.get(); }
    public final void setOpacity(double v) { opacityProperty().set(v); }
    public final double getRotate() { return rotate == null ? 0 : rotate.get(); }
    public final void setRotate(double v) { rotateProperty().set(v); }
    public final double getScaleX() { return scaleX == null ? 1 : scaleX.get(); }
    public final void setScaleX(double v) { scaleXProperty().set(v); }
    public final double getScaleY() { return scaleY == null ? 1 : scaleY.get(); }
    public final void setScaleY(double v) { scaleYProperty().set(v); }
    public final double getTranslateX() { return translateX == null ? 0 : translateX.get(); }
    public final void setTranslateX(double v) { translateXProperty().set(v); }
    public final double getTranslateY() { return translateY == null ? 0 : translateY.get(); }
    public final void setTranslateY(double v) { translateYProperty().set(v); }
    public final double getLayoutX() { return layoutX == null ? 0 : layoutX.get(); }
    public final void setLayoutX(double v) { layoutXProperty().set(v); }
    public final double getLayoutY() { return layoutY == null ? 0 : layoutY.get(); }
    public final void setLayoutY(double v) { layoutYProperty().set(v); }
    public void relocate(double x, double y) { setLayoutX(x); setLayoutY(y); }
    public final String getStyle() { return style == null ? "" : style.get(); }
    public final void setStyle(String v) { styleProperty().set(checked(v)); }
    public final Effect getEffect() { return effect == null ? null : effect.get(); }
    public final void setEffect(Effect v) { effectProperty().set(v); }
    public final Cursor getCursor() { return cursor == null ? null : cursor.get(); }
    public final void setCursor(Cursor v) { cursorProperty().set(v); }
}
