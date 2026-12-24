package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/** What {@link XYChart.Data} is made of: its values, its node, and the values it shows while the chart animates. */
abstract class XYDatum<X, Y> {
    final ObjectProperty<X> xValue = new SimpleObjectProperty<>(this, "XValue");
    final ObjectProperty<Y> yValue = new SimpleObjectProperty<>(this, "YValue");
    final ObjectProperty<Object> extraValue = new SimpleObjectProperty<>(this, "extraValue");
    final ObjectProperty<Node> node = new SimpleObjectProperty<>(this, "node");
    final ObjectProperty<X> currentX = new SimpleObjectProperty<>(this, "currentX");
    final ObjectProperty<Y> currentY = new SimpleObjectProperty<>(this, "currentY");
    final ObjectProperty<Object> currentExtra = new SimpleObjectProperty<>(this, "currentExtraValue");
    private Timeline moveX, moveY, moveExtra;
    /** A fade on its way, if any. */
    Animation fade;
    XYChart.Series<X, Y> series;

    XYDatum() {
        xValue.addListener((o, was, now) -> moveX = changed(moveX, currentX, now));
        yValue.addListener((o, was, now) -> moveY = changed(moveY, currentY, now));
        extraValue.addListener((o, was, now) -> moveExtra = changed(moveExtra, currentExtra, now));
        currentX.addListener(o -> redraw());
        currentY.addListener(o -> redraw());
        currentExtra.addListener(o -> redraw());
        node.addListener((o, was, now) -> { if (series != null && series.chart != null) XYChart.swap(series.chart, was, now); });
    }

    /** Joining a chart: shown where its values are, and no longer going. */
    void arrive(XYChart.Series<X, Y> into) {
        series = into;
        if (moveX != null) moveX.stop();
        if (moveY != null) moveY.stop();
        if (moveExtra != null) moveExtra.stop();
        currentX.set(xValue.get());
        currentY.set(yValue.get());
        currentExtra.set(extraValue.get());
        if (fade != null) {
            fade.stop();
            fade = null;
            if (node.get() != null) node.get().setOpacity(1);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private <T> Timeline changed(Timeline running, ObjectProperty<T> current, T target) {
        XYChart chart = series == null ? null : series.chart;
        if (chart == null || !chart.shouldAnimate() || !(current.get() instanceof Number && target instanceof Number)) {
            if (running != null) running.stop();
            current.set(target);
            running = null;
        } else running = Glide.to(running, current, (T) (Object) Double.valueOf(((Number) target).doubleValue()));
        if (chart != null) {
            chart.dataItemChanged((XYChart.Data) this);
            chart.changed();
        }
        return running;
    }

    private void redraw() { if (series != null && series.chart != null) series.chart.changed(); }

    /** Starts from these values and moves to the item's own. */
    void enter(X x, Y y) {
        currentX.set(x);
        currentY.set(y);
        moveX = changed(moveX, currentX, xValue.get());
        moveY = changed(moveY, currentY, yValue.get());
    }

    public ObjectProperty<X> XValueProperty() { return xValue; }
    public X getXValue() { return xValue.get(); }
    public void setXValue(X value) { xValue.set(value); }
    public ObjectProperty<Y> YValueProperty() { return yValue; }
    public Y getYValue() { return yValue.get(); }
    public void setYValue(Y value) { yValue.set(value); }
    public ObjectProperty<Object> extraValueProperty() { return extraValue; }
    public Object getExtraValue() { return extraValue.get(); }
    public void setExtraValue(Object value) { extraValue.set(value); }
    public ObjectProperty<Node> nodeProperty() { return node; }
    public Node getNode() { return node.get(); }
    public void setNode(Node value) { node.set(value); }
    @Override public String toString() { return "Data[" + getXValue() + "," + getYValue() + "," + getExtraValue() + "]"; }
}
