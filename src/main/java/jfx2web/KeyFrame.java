package jfx2web;

import java.util.List;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Duration;

/** A time on a timeline, the values reached there and what to run then. */
public final class KeyFrame {
    private final Duration time;
    private final String name;
    private final EventHandler<ActionEvent> onFinished;
    private final List<KeyValue> values;

    public KeyFrame(Duration time, KeyValue... values) { this(time, null, null, values); }

    public KeyFrame(Duration time, EventHandler<ActionEvent> onFinished, KeyValue... values) { this(time, null, onFinished, values); }

    public KeyFrame(Duration time, String name, KeyValue... values) { this(time, name, null, values); }

    public KeyFrame(Duration time, String name, EventHandler<ActionEvent> onFinished, KeyValue... values) {
        this.time = time;
        this.name = name;
        this.onFinished = onFinished;
        this.values = List.of(values);
    }

    public Duration getTime() { return time; }
    public String getName() { return name; }
    public EventHandler<ActionEvent> getOnFinished() { return onFinished; }
    public List<KeyValue> getValues() { return values; }
}
