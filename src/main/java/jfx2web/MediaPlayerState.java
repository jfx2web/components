package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;

/** What a {@link MediaPlayer} tells: its status, times, error and handlers. */
public abstract class MediaPlayerState {
    final ReadOnlyObjectWrapper<MediaPlayer.Status> status = new ReadOnlyObjectWrapper<>(this, "status", MediaPlayer.Status.UNKNOWN);
    final ReadOnlyObjectWrapper<Duration> currentTime = new ReadOnlyObjectWrapper<>(this, "currentTime", Duration.ZERO);
    final ReadOnlyObjectWrapper<Duration> totalDuration = new ReadOnlyObjectWrapper<>(this, "totalDuration", Duration.UNKNOWN);
    final ReadOnlyObjectWrapper<MediaException> error = new ReadOnlyObjectWrapper<>(this, "error");
    final ObjectProperty<Runnable> onReady = handler("onReady"), onPlaying = handler("onPlaying"), onPaused = handler("onPaused");
    final ObjectProperty<Runnable> onStopped = handler("onStopped"), onEndOfMedia = handler("onEndOfMedia"), onError = handler("onError");

    MediaPlayerState() { }

    private ObjectProperty<Runnable> handler(String name) { return new SimpleObjectProperty<>(this, name); }

    static void run(ObjectProperty<Runnable> handler) { if (handler.get() != null) handler.get().run(); }

    public final ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() { return status.getReadOnlyProperty(); }
    public final MediaPlayer.Status getStatus() { return status.get(); }
    public final ReadOnlyObjectProperty<Duration> currentTimeProperty() { return currentTime.getReadOnlyProperty(); }
    public final Duration getCurrentTime() { return currentTime.get(); }
    public final ReadOnlyObjectProperty<Duration> totalDurationProperty() { return totalDuration.getReadOnlyProperty(); }
    public final Duration getTotalDuration() { return totalDuration.get(); }
    public final ReadOnlyObjectProperty<MediaException> errorProperty() { return error.getReadOnlyProperty(); }
    public final MediaException getError() { return error.get(); }
    public final ObjectProperty<Runnable> onReadyProperty() { return onReady; }
    public final void setOnReady(Runnable value) { onReady.set(value); }
    public final Runnable getOnReady() { return onReady.get(); }
    public final ObjectProperty<Runnable> onPlayingProperty() { return onPlaying; }
    public final void setOnPlaying(Runnable value) { onPlaying.set(value); }
    public final Runnable getOnPlaying() { return onPlaying.get(); }
    public final ObjectProperty<Runnable> onPausedProperty() { return onPaused; }
    public final void setOnPaused(Runnable value) { onPaused.set(value); }
    public final Runnable getOnPaused() { return onPaused.get(); }
    public final ObjectProperty<Runnable> onStoppedProperty() { return onStopped; }
    public final void setOnStopped(Runnable value) { onStopped.set(value); }
    public final Runnable getOnStopped() { return onStopped.get(); }
    public final ObjectProperty<Runnable> onEndOfMediaProperty() { return onEndOfMedia; }
    public final void setOnEndOfMedia(Runnable value) { onEndOfMedia.set(value); }
    public final Runnable getOnEndOfMedia() { return onEndOfMedia.get(); }
    public final ObjectProperty<Runnable> onErrorProperty() { return onError; }
    public final void setOnError(Runnable value) { onError.set(value); }
    public final Runnable getOnError() { return onError.get(); }
}
