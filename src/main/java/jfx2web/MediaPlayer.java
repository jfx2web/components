package jfx2web;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.util.Duration;
import org.teavm.jso.JSObject;

/**
 * Plays a {@link Media}, shown or not; a {@link MediaView} shows the video. A browser may refuse to start sound before the
 * user has done something on the page: onError is then run and {@link #getError} says why. No balance, spectrum, markers,
 * start or stop time.
 */
public final class MediaPlayer extends MediaPlayerState {
    public static final int INDEFINITE = -1;

    private final Media media;
    final JSObject element;
    final DoubleProperty volume = new SimpleDoubleProperty(this, "volume", 1);
    final DoubleProperty rate = new SimpleDoubleProperty(this, "rate", 1);
    final BooleanProperty mute = new SimpleBooleanProperty(this, "mute");
    final BooleanProperty autoPlay = new SimpleBooleanProperty(this, "autoPlay");
    final IntegerProperty cycleCount = new SimpleIntegerProperty(this, "cycleCount", 1);
    final ReadOnlyIntegerWrapper currentCount = new ReadOnlyIntegerWrapper(this, "currentCount");

    public MediaPlayer(Media media) {
        this.media = media;
        element = MediaDom.create(media.source, this::told);
        volume.addListener((o, was, now) -> MediaDom.volume(element, Math.max(0, Math.min(1, now.doubleValue()))));
        mute.addListener((o, was, now) -> MediaDom.mute(element, now));
        rate.addListener((o, was, now) -> MediaDom.rate(element, now.doubleValue() <= 0 ? 0 : Math.max(0.0625, Math.min(8, now.doubleValue()))));
        autoPlay.addListener((o, was, now) -> { if (now && getStatus() == MediaStatus.READY) play(); });
    }

    public void play() { if (getStatus() != MediaStatus.DISPOSED) MediaDom.play(element); }

    public void pause() {
        var now = getStatus();
        if (now == MediaStatus.DISPOSED || now == MediaStatus.STOPPED) return;
        MediaDom.pause(element);
        if (now != MediaStatus.UNKNOWN) paused();
    }

    /** Stops and goes back to the start. */
    public void stop() {
        if (getStatus() == MediaStatus.DISPOSED) return;
        status.set(MediaStatus.STOPPED);
        MediaDom.pause(element);
        MediaDom.time(element, 0);
        currentTime.set(Duration.ZERO);
        currentCount.set(0);
        run(onStopped);
    }

    public void seek(Duration to) {
        if (getStatus() == MediaStatus.DISPOSED || to == null || to.isUnknown()) return;
        MediaDom.time(element, to.isIndefinite() ? MediaDom.duration(element) : Math.max(0, to.toSeconds()));
    }

    public void dispose() {
        status.set(MediaStatus.DISPOSED);
        MediaDom.release(element);
    }

    private void paused() {
        if (getStatus() == MediaStatus.PAUSED) return;
        status.set(MediaStatus.PAUSED);
        run(onPaused);
    }

    private void told(String name, String detail) {
        if (getStatus() == MediaStatus.DISPOSED) return;
        switch (name) {
            case "loadedmetadata" -> ready();
            case "timeupdate" -> currentTime.set(Duration.seconds(MediaDom.time(element)));
            case "playing" -> {
                if (MediaDom.paused(element)) return;
                status.set(MediaStatus.PLAYING);
                run(onPlaying);
            }
            // the browser pauses at the end, which JavaFX does not
            case "pause" -> { if (getStatus() != MediaStatus.STOPPED && MediaDom.paused(element) && !MediaDom.ended(element)) paused(); }
            case "ended" -> ended();
            case "waiting" -> { if (getStatus() == MediaStatus.PLAYING) status.set(MediaStatus.STALLED); }
            default -> {
                error.set(new MediaException(detail));
                if (!detail.startsWith("the browser refused")) status.set(MediaStatus.HALTED);
                run(onError);
            }
        }
    }

    private void ready() {
        var seconds = MediaDom.duration(element);
        var length = Double.isInfinite(seconds) ? Duration.INDEFINITE : Duration.seconds(seconds);
        media.duration.set(length);
        media.width.set(MediaDom.width(element));
        media.height.set(MediaDom.height(element));
        totalDuration.set(length);
        if (getStatus() != MediaStatus.UNKNOWN) return;
        status.set(MediaStatus.READY);
        run(onReady);
        if (autoPlay.get()) play();
    }

    private void ended() {
        currentCount.set(currentCount.get() + 1);
        var again = cycleCount.get() == INDEFINITE || currentCount.get() < cycleCount.get();
        run(onEndOfMedia);
        if (!again) return;
        MediaDom.time(element, 0);
        play();
    }

    public Media getMedia() { return media; }
    public DoubleProperty volumeProperty() { return volume; }
    public double getVolume() { return volume.get(); }
    public void setVolume(double value) { volume.set(value); }
    public DoubleProperty rateProperty() { return rate; }
    public double getRate() { return rate.get(); }
    public void setRate(double value) { rate.set(value); }
    public BooleanProperty muteProperty() { return mute; }
    public boolean isMute() { return mute.get(); }
    public void setMute(boolean value) { mute.set(value); }
    public BooleanProperty autoPlayProperty() { return autoPlay; }
    public boolean isAutoPlay() { return autoPlay.get(); }
    public void setAutoPlay(boolean value) { autoPlay.set(value); }
    public IntegerProperty cycleCountProperty() { return cycleCount; }
    public int getCycleCount() { return cycleCount.get(); }
    public void setCycleCount(int value) { cycleCount.set(value); }
    public javafx.beans.property.ReadOnlyIntegerProperty currentCountProperty() { return currentCount.getReadOnlyProperty(); }
    public int getCurrentCount() { return currentCount.get(); }
}
