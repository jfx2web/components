package jfx2web;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.value.WritableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

/** JavaFX's Timeline: properties go from the values they have when it starts through those of its key frames. */
public final class Timeline extends Animation {
    private final ObservableList<KeyFrame> keyFrames = FXCollections.observableArrayList();
    private final Map<WritableValue<Object>, Object> start = new HashMap<>();
    private List<KeyFrame> sorted = List.of();

    public Timeline(KeyFrame... frames) { keyFrames.addAll(frames); }

    public ObservableList<KeyFrame> getKeyFrames() { return keyFrames; }

    @Override
    double cycle() {
        var end = 0.0;
        for (var f : keyFrames) end = Math.max(end, f.getTime().toMillis());
        return end;
    }

    @Override
    protected void prepare(Node node) {
        sorted = new ArrayList<>(keyFrames);
        sorted.sort(Comparator.comparingDouble(f -> f.getTime().toMillis()));
        start.clear();
        for (var f : sorted) for (var v : f.getValues()) if (!start.containsKey(v.target)) start.put(v.target, v.target.getValue());
    }

    @Override
    void frame(double from, double to) {
        for (var entry : start.entrySet()) write(entry.getKey(), entry.getValue(), to);
        var forward = to >= from;
        for (var i = 0; i < sorted.size(); i++) {
            var f = sorted.get(forward ? i : sorted.size() - 1 - i);
            var t = f.getTime().toMillis();
            // the frame at the very start of a cycle belongs to the step that leaves it
            var reached = forward ? t > from && t <= to || t == 0 && from == 0 && to > 0 : t < from && t >= to;
            if (reached && f.getOnFinished() != null) f.getOnFinished().handle(new ActionEvent(this, null));
        }
    }

    /**
     * The value between two key frames of which one has a tangent interpolator: JavaFX's cubic Bezier over the fraction
     * done, its inner points a third of the way along each tangent.
     */
    private static Object tangent(Object from, Interpolator leaving, Object to, Interpolator arriving, double span, double t) {
        double p0 = ((Number) from).doubleValue(), p3 = ((Number) to).doubleValue();
        var p1 = leaving == null || leaving.outTime == 0 ? p0 : p0 + (leaving.outValue - p0) * span / leaving.outTime / 3;
        var p2 = arriving.inTime == 0 ? p3 : p3 + (arriving.inValue - p3) * span / arriving.inTime / 3;
        var r = 1 - t;
        return Interpolator.number(r * r * r * p0 + 3 * r * r * t * p1 + 3 * r * t * t * p2 + t * t * t * p3, to);
    }

    private void write(WritableValue<Object> target, Object initial, double at) {
        var was = initial;
        Interpolator leaving = null;
        var since = 0.0;
        for (var f : sorted) for (var v : f.getValues()) {
            if (v.target != target) continue;
            var t = f.getTime().toMillis();
            if (t <= at) {
                was = v.end;
                since = t;
                leaving = v.interpolator;
                continue;
            }
            var done = (at - since) / (t - since);
            var curved = was instanceof Number && (v.interpolator.inTime > 0 || leaving != null && leaving.outTime > 0);
            target.setValue(curved ? tangent(was, leaving, v.end, v.interpolator, t - since, done) : v.interpolator.interpolate(was, v.end, done));
            return;
        }
        target.setValue(was);
    }
}
