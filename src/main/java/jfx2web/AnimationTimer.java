package jfx2web;

/** As JavaFX's: {@link #handle} once a frame while started, {@code now} in nanoseconds. Frames stop while the tab is hidden. */
public abstract class AnimationTimer {
    private final Pulse.Tick tick = now -> handle((long) (now * 1_000_000));

    public abstract void handle(long now);

    public void start() { Pulse.add(tick); }
    public void stop() { Pulse.remove(tick); }
}
