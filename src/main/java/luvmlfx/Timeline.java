package luvmlfx;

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
    void prepare(Node node) {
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

    private void write(WritableValue<Object> target, Object initial, double at) {
        var was = initial;
        var since = 0.0;
        for (var f : sorted) for (var v : f.getValues()) {
            if (v.target != target) continue;
            var t = f.getTime().toMillis();
            if (t <= at) {
                was = v.end;
                since = t;
                continue;
            }
            target.setValue(v.interpolator.interpolate(was, v.end, (at - since) / (t - since)));
            return;
        }
        target.setValue(was);
    }
}
