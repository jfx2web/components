package javafx.scene.media;

import jfx2web.MediaDom;
import jfx2web.MediaPlayerState;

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
 * user has done something on the page: onError is then run and {@link #getError} says why. No balance or markers; it
 * plays the whole media: getStartTime and getStopTime are its ends.
 */
public final class MediaPlayer extends MediaPlayerState {
    public static final int INDEFINITE = -1;

    public enum Status { UNKNOWN, READY, PAUSED, PLAYING, STOPPED, STALLED, HALTED, DISPOSED }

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
        autoPlay.addListener((o, was, now) -> { if (now && getStatus() == Status.READY) play(); });
    }

    public void play() { if (getStatus() != Status.DISPOSED) MediaDom.play(element); }

    public void pause() {
        var now = getStatus();
        if (now == Status.DISPOSED || now == Status.STOPPED) return;
        MediaDom.pause(element);
        if (now != Status.UNKNOWN) paused();
    }

    /** Stops and goes back to the start. */
    public void stop() {
        if (getStatus() == Status.DISPOSED) return;
        web_status.set(Status.STOPPED);
        MediaDom.pause(element);
        MediaDom.time(element, 0);
        web_currentTime.set(Duration.ZERO);
        currentCount.set(0);
        web_run(web_onStopped);
    }

    public void seek(Duration to) {
        if (getStatus() == Status.DISPOSED || to == null || to.isUnknown()) return;
        MediaDom.time(element, to.isIndefinite() ? MediaDom.duration(element) : Math.max(0, to.toSeconds()));
    }

    public void dispose() {
        web_status.set(Status.DISPOSED);
        MediaDom.release(element);
    }

    private void paused() {
        if (getStatus() == Status.PAUSED) return;
        web_status.set(Status.PAUSED);
        web_run(web_onPaused);
    }

    private void told(String name, String detail) {
        if (getStatus() == Status.DISPOSED) return;
        switch (name) {
            case "loadedmetadata" -> ready();
            case "timeupdate" -> web_currentTime.set(Duration.seconds(MediaDom.time(element)));
            case "playing" -> {
                if (MediaDom.paused(element)) return;
                web_status.set(Status.PLAYING);
                web_run(web_onPlaying);
            }
            // the browser pauses at the end, which JavaFX does not
            case "pause" -> { if (getStatus() != Status.STOPPED && MediaDom.paused(element) && !MediaDom.ended(element)) paused(); }
            case "ended" -> ended();
            case "waiting" -> { if (getStatus() == Status.PLAYING) web_status.set(Status.STALLED); }
            default -> {
                web_error.set(new MediaException(detail));
                if (!detail.startsWith("the browser refused")) web_status.set(Status.HALTED);
                web_run(web_onError);
            }
        }
    }

    private void ready() {
        var seconds = MediaDom.duration(element);
        var length = Double.isInfinite(seconds) ? Duration.INDEFINITE : Duration.seconds(seconds);
        media.duration.set(length);
        media.width.set(MediaDom.width(element));
        media.height.set(MediaDom.height(element));
        web_totalDuration.set(length);
        if (getStatus() != Status.UNKNOWN) return;
        web_status.set(Status.READY);
        web_run(web_onReady);
        if (autoPlay.get()) play();
    }

    private void ended() {
        currentCount.set(currentCount.get() + 1);
        var again = cycleCount.get() == INDEFINITE || currentCount.get() < cycleCount.get();
        web_run(web_onEndOfMedia);
        if (!again) return;
        MediaDom.time(element, 0);
        play();
    }

    private AudioSpectrumListener listener;
    private double interval = 0.1;
    private int bands = 128, threshold = -60;
    private JSObject spectrum;

    /**
     * Told the loudness of each frequency band (in decibels, never below the threshold) while playing. The browser gives no
     * phases: they are 0. Sound from another site is measured only if that site allows it (CORS); without that it is silence.
     */
    public void setAudioSpectrumListener(AudioSpectrumListener value) {
        listener = value;
        if (spectrum != null) MediaDom.unlisten(spectrum);
        spectrum = value == null ? null : MediaDom.listen(element, interval, bands, threshold, (time, loud) -> {
            if (listener != null && getStatus() == Status.PLAYING) listener.spectrumDataUpdate(time, interval, loud, new float[loud.length]);
        });
    }

    private void relisten() { if (listener != null) setAudioSpectrumListener(listener); }
    public AudioSpectrumListener getAudioSpectrumListener() { return listener; }
    public double getAudioSpectrumInterval() { return interval; }
    public void setAudioSpectrumInterval(double seconds) { interval = seconds; relisten(); }
    public int getAudioSpectrumNumBands() { return bands; }
    public void setAudioSpectrumNumBands(int value) { bands = Math.max(2, value); relisten(); }
    public int getAudioSpectrumThreshold() { return threshold; }
    public void setAudioSpectrumThreshold(int decibels) { threshold = Math.min(0, decibels); relisten(); }

    public Duration getStartTime() { return Duration.ZERO; }
    public Duration getStopTime() { return getTotalDuration(); }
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
