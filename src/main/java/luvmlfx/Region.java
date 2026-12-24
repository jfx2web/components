package luvmlfx;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import luvx.mutable.MutableElement_I;

/** A parent with padding and min, preferred and maximum sizes, mapped to the CSS properties of the same meaning. Nothing is measured. */
public abstract class Region extends Parent {
    public static final double USE_COMPUTED_SIZE = -1;
    public static final double USE_PREF_SIZE = Double.NEGATIVE_INFINITY;

    /** Null until set, so that the stylesheet's padding holds. */
    final ObjectProperty<Insets> padding = new SimpleObjectProperty<>(this, "padding");
    final DoubleProperty minWidth = size("minWidth"), prefWidth = size("prefWidth"), maxWidth = size("maxWidth");
    final DoubleProperty minHeight = size("minHeight"), prefHeight = size("prefHeight"), maxHeight = size("maxHeight");

    /** Where a plain Pane places this region. */
    final DoubleProperty layoutX = new SimpleDoubleProperty(this, "layoutX"), layoutY = new SimpleDoubleProperty(this, "layoutY");

    protected Region() {
        layoutX.addListener((o, was, now) -> constrained());
        layoutY.addListener((o, was, now) -> constrained());
        maxWidth.addListener((o, was, now) -> constrained());
        maxHeight.addListener((o, was, now) -> constrained());
    }

    private DoubleProperty size(String name) { return new SimpleDoubleProperty(this, name, USE_COMPUTED_SIZE); }

    @Override protected boolean fillsWidth() { return maxWidth.get() == Double.MAX_VALUE; }
    @Override protected boolean fillsHeight() { return maxHeight.get() == Double.MAX_VALUE; }

    @Override
    void decorate(MutableElement_I<?> el) {
        el.addAttributes(Bind.styleIfSet("box-sizing", new SimpleStringProperty("border-box")),
            Bind.styleIfSet("padding", padding.map(Insets::css)),
            Bind.styleIfSet("width", css(prefWidth, prefWidth)), Bind.styleIfSet("height", css(prefHeight, prefHeight)),
            Bind.styleIfSet("min-width", css(minWidth, prefWidth)), Bind.styleIfSet("min-height", css(minHeight, prefHeight)),
            Bind.styleIfSet("max-width", css(maxWidth, prefWidth)), Bind.styleIfSet("max-height", css(maxHeight, prefHeight)));
    }

    private static javafx.beans.value.ObservableValue<String> css(DoubleProperty size, DoubleProperty pref) {
        return Bindings.createStringBinding(() -> {
            var v = size.get() == USE_PREF_SIZE ? pref.get() : size.get();
            if (v == USE_COMPUTED_SIZE || v == USE_PREF_SIZE) return null;
            if (v == Double.MAX_VALUE) return size == pref ? "100%" : null;
            return v + "px";
        }, size, pref);
    }

    public void setMinSize(double width, double height) { setMinWidth(width); setMinHeight(height); }
    public void setPrefSize(double width, double height) { setPrefWidth(width); setPrefHeight(height); }
    public void setMaxSize(double width, double height) { setMaxWidth(width); setMaxHeight(height); }

    public final DoubleProperty layoutXProperty() { return layoutX; }
    public final double getLayoutX() { return layoutX.get(); }
    public final void setLayoutX(double value) { layoutX.set(value); }
    public final DoubleProperty layoutYProperty() { return layoutY; }
    public final double getLayoutY() { return layoutY.get(); }
    public final void setLayoutY(double value) { layoutY.set(value); }
    public void relocate(double x, double y) { setLayoutX(x); setLayoutY(y); }
    public final ObjectProperty<Insets> paddingProperty() { return padding; }
    public final Insets getPadding() { return padding.get() == null ? Insets.EMPTY : padding.get(); }
    public final void setPadding(Insets value) { padding.set(value); }
    public final DoubleProperty minWidthProperty() { return minWidth; }
    public final double getMinWidth() { return minWidth.get(); }
    public final void setMinWidth(double value) { minWidth.set(value); }
    public final DoubleProperty prefWidthProperty() { return prefWidth; }
    public final double getPrefWidth() { return prefWidth.get(); }
    public final void setPrefWidth(double value) { prefWidth.set(value); }
    public final DoubleProperty maxWidthProperty() { return maxWidth; }
    public final double getMaxWidth() { return maxWidth.get(); }
    public final void setMaxWidth(double value) { maxWidth.set(value); }
    public final DoubleProperty minHeightProperty() { return minHeight; }
    public final double getMinHeight() { return minHeight.get(); }
    public final void setMinHeight(double value) { minHeight.set(value); }
    public final DoubleProperty prefHeightProperty() { return prefHeight; }
    public final double getPrefHeight() { return prefHeight.get(); }
    public final void setPrefHeight(double value) { prefHeight.set(value); }
    public final DoubleProperty maxHeightProperty() { return maxHeight; }
    public final double getMaxHeight() { return maxHeight.get(); }
    public final void setMaxHeight(double value) { maxHeight.set(value); }
}
