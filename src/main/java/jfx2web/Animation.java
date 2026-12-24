package jfx2web;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Duration;

/** JavaFX's Animation: play, pause, stop, cycles, autoReverse, rate, delay and onFinished, driven by the browser's frames. */
public abstract class Animation {
    public enum Status { PAUSED, RUNNING, STOPPED }

    public static final int INDEFINITE = -1;

    final DoubleProperty rate = new SimpleDoubleProperty(this, "rate", 1);
    final IntegerProperty cycleCount = new SimpleIntegerProperty(this, "cycleCount", 1);
    final BooleanProperty autoReverse = new SimpleBooleanProperty(this, "autoReverse");
    final ObjectProperty<EventHandler<ActionEvent>> onFinished = new SimpleObjectProperty<>(this, "onFinished");
    final ObjectProperty<Duration> delay = new SimpleObjectProperty<>(this, "delay", Duration.ZERO);
    private final ReadOnlyObjectWrapper<Status> status = new ReadOnlyObjectWrapper<>(this, "status", Status.STOPPED);
    private final ReadOnlyObjectWrapper<Duration> currentTime = new ReadOnlyObjectWrapper<>(this, "currentTime", Duration.ZERO);
    /** Milliseconds into all the cycles, after the delay. */
    private double position, waited, last;
    private boolean finished, prepared;
    private final Pulse.Tick tick = this::tick;

    /** One cycle in milliseconds. */
    abstract double cycle();

    /** Takes the values the animation starts from, when it is first entered; {@code node} is the parent's, if any. */
    protected void prepare(Node node) { }

    /** Shows the state at {@code to} within a cycle, having come from {@code from} (which is above it when going backwards). */
    abstract void frame(double from, double to);

    /** Forgets the start values, so that the next play takes them again. */
    void reset() { prepared = false; }

    final void enter(Node node) {
        if (prepared) return;
        prepared = true;
        prepare(node);
    }

    private double total() {
        var d = cycle();
        return d <= 0 ? 0 : getCycleCount() == INDEFINITE ? Double.POSITIVE_INFINITY : d * getCycleCount();
    }

    /** Delay and all cycles: what a parent animation gives this one. */
    final double length() { return delay.get().toMillis() + total(); }

    /** For a parent: from one time to another, both counted from its start of this animation, delay included. */
    final void step(double from, double to) {
        var wait = delay.get().toMillis();
        if (Math.max(from, to) >= wait) move(Math.max(0, from - wait), Math.max(0, to - wait));
        if (to > from && to >= length() && from < length()) done();
    }

    private void move(double from, double to) {
        var d = cycle();
        if (d <= 0) {
            frame(0, 0);
            return;
        }
        if (d == Double.POSITIVE_INFINITY) {
            // an endless animation among a transition's children: one cycle that never ends
            if (from != to) frame(from, to);
            return;
        }
        var count = getCycleCount() == INDEFINITE ? Integer.MAX_VALUE : getCycleCount();
        if (to >= from) {
            for (var c = (int) (from / d); c < count && c * d < to; c++) part(c, Math.max(from - c * d, 0), Math.min(to - c * d, d), d);
        } else {
            for (var c = Math.min(count - 1, (int) Math.ceil(from / d) - 1); c >= 0 && (c + 1) * d > to; c--)
                part(c, Math.min(from - c * d, d), Math.max(to - c * d, 0), d);
        }
    }

    private void part(int cycle, double a, double b, double d) {
        if (isAutoReverse() && cycle % 2 == 1) frame(d - a, d - b);
        else frame(a, b);
    }

    private void done() {
        var handler = onFinished.get();
        if (handler != null) handler.handle(new ActionEvent(this, null));
    }

    private void tick(double now) {
        var dt = last < 0 ? 0 : Math.min(1000, now - last);
        last = now;
        var wait = delay.get().toMillis();
        if (waited < wait) {
            waited += dt;
            if (waited < wait) return;
            dt = waited - wait;
        }
        var from = position;
        var total = total();
        var to = Math.max(0, Math.min(total, from + dt * getRate()));
        position = to;
        enter(null);
        move(from, to);
        currentTime.set(Duration.millis(position));
        if (getStatus() == Status.RUNNING && position == to && (getRate() > 0 && to >= total || getRate() < 0 && to <= 0)) {
            finished = true;
            Pulse.remove(tick);
            status.set(Status.STOPPED);
            done();
        }
    }

    public void play() {
        if (getStatus() == Status.RUNNING) return;
        if (getStatus() == Status.STOPPED) {
            var total = total();
            if (finished) position = getRate() < 0 && total < Double.POSITIVE_INFINITY ? total : 0;
            finished = false;
            waited = position > 0 ? delay.get().toMillis() : 0;
            reset();
        }
        last = -1;
        status.set(Status.RUNNING);
        Pulse.add(tick);
    }

    public void playFromStart() {
        stop();
        setRate(Math.abs(getRate()));
        play();
    }

    public void playFrom(Duration time) {
        jumpTo(time);
        play();
    }

    /** The state at the current position, without running any key frame's handler. */
    private void show() {
        var d = cycle();
        if (d <= 0) return;
        var c = Math.floor(position / d);
        if (c > 0 && position == c * d) c--;
        var at = c == 0 ? position : position - c * d;
        if (isAutoReverse() && c % 2 == 1) at = d - at;
        enter(null);
        frame(at, at);
    }

    public void jumpTo(Duration time) {
        position = Math.max(0, Math.min(total(), time.toMillis()));
        finished = false;
        waited = delay.get().toMillis();
        currentTime.set(Duration.millis(position));
        if (getStatus() != Status.STOPPED) show();
    }

    public void pause() {
        if (getStatus() != Status.RUNNING) return;
        Pulse.remove(tick);
        status.set(Status.PAUSED);
    }

    /** Stops and goes back to the start; what was animated keeps the value it has, as in JavaFX. */
    public void stop() {
        Pulse.remove(tick);
        status.set(Status.STOPPED);
        position = 0;
        finished = false;
        currentTime.set(Duration.ZERO);
    }

    public final ReadOnlyObjectProperty<Status> statusProperty() { return status.getReadOnlyProperty(); }
    public final Status getStatus() { return status.get(); }
    public final ReadOnlyObjectProperty<Duration> currentTimeProperty() { return currentTime.getReadOnlyProperty(); }
    public final Duration getCurrentTime() { return currentTime.get(); }
    public final Duration getCycleDuration() { return Duration.millis(cycle()); }
    public final Duration getTotalDuration() { return total() == Double.POSITIVE_INFINITY ? Duration.INDEFINITE : Duration.millis(total()); }
    public final DoubleProperty rateProperty() { return rate; }
    public final double getRate() { return rate.get(); }
    public final void setRate(double v) { rate.set(v); }
    public final IntegerProperty cycleCountProperty() { return cycleCount; }
    public final int getCycleCount() { return cycleCount.get(); }
    public final void setCycleCount(int v) { cycleCount.set(v); }
    public final BooleanProperty autoReverseProperty() { return autoReverse; }
    public final boolean isAutoReverse() { return autoReverse.get(); }
    public final void setAutoReverse(boolean v) { autoReverse.set(v); }
    public final ObjectProperty<EventHandler<ActionEvent>> onFinishedProperty() { return onFinished; }
    public final EventHandler<ActionEvent> getOnFinished() { return onFinished.get(); }
    public final void setOnFinished(EventHandler<ActionEvent> v) { onFinished.set(v); }
    public final ObjectProperty<Duration> delayProperty() { return delay; }
    public final Duration getDelay() { return delay.get(); }
    public final void setDelay(Duration v) { delay.set(v); }
}
