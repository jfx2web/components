package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/** One value of a series: JavaFX's XYChart.Data. */
public class Data<X, Y> {
    final ObjectProperty<X> xValue = new SimpleObjectProperty<>(this, "XValue");
    final ObjectProperty<Y> yValue = new SimpleObjectProperty<>(this, "YValue");
    /** The bubble's radius in a BubbleChart. */
    final ObjectProperty<Object> extraValue = new SimpleObjectProperty<>(this, "extraValue");
    Series<X, Y> series;

    public Data() {
        xValue.addListener(o -> changed());
        yValue.addListener(o -> changed());
        extraValue.addListener(o -> changed());
    }

    public Data(X xValue, Y yValue) {
        this();
        this.xValue.set(xValue);
        this.yValue.set(yValue);
    }

    public Data(X xValue, Y yValue, Object extraValue) {
        this(xValue, yValue);
        this.extraValue.set(extraValue);
    }

    private void changed() { if (series != null) series.changed(); }

    double extra() { return extraValue.get() instanceof Number n ? n.doubleValue() : 1; }

    public final ObjectProperty<X> XValueProperty() { return xValue; }
    public final X getXValue() { return xValue.get(); }
    public final void setXValue(X value) { xValue.set(value); }
    public final ObjectProperty<Y> YValueProperty() { return yValue; }
    public final Y getYValue() { return yValue.get(); }
    public final void setYValue(Y value) { yValue.set(value); }
    public final ObjectProperty<Object> extraValueProperty() { return extraValue; }
    public final Object getExtraValue() { return extraValue.get(); }
    public final void setExtraValue(Object value) { extraValue.set(value); }
}
