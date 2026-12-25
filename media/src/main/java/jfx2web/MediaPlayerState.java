package jfx2web;

import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;

/** What a {@link MediaPlayer} tells: its status, times, error and handlers. */
public abstract class MediaPlayerState {
    public final ReadOnlyObjectWrapper<MediaPlayer.Status> web_status = new ReadOnlyObjectWrapper<>(this, "status", MediaPlayer.Status.UNKNOWN);
    public final ReadOnlyObjectWrapper<Duration> web_currentTime = new ReadOnlyObjectWrapper<>(this, "currentTime", Duration.ZERO);
    public final ReadOnlyObjectWrapper<Duration> web_totalDuration = new ReadOnlyObjectWrapper<>(this, "totalDuration", Duration.UNKNOWN);
    public final ReadOnlyObjectWrapper<MediaException> web_error = new ReadOnlyObjectWrapper<>(this, "error");
    public final ObjectProperty<Runnable> web_onReady = handler("onReady"), web_onPlaying = handler("onPlaying"), web_onPaused = handler("onPaused");
    public final ObjectProperty<Runnable> web_onStopped = handler("onStopped"), web_onEndOfMedia = handler("onEndOfMedia"), web_onError = handler("onError");

    public MediaPlayerState() { }

    private ObjectProperty<Runnable> handler(String name) { return new SimpleObjectProperty<>(this, name); }

    public static void web_run(ObjectProperty<Runnable> handler) { if (handler.get() != null) handler.get().run(); }

    public final ReadOnlyObjectProperty<MediaPlayer.Status> statusProperty() { return web_status.getReadOnlyProperty(); }
    public final MediaPlayer.Status getStatus() { return web_status.get(); }
    public final ReadOnlyObjectProperty<Duration> currentTimeProperty() { return web_currentTime.getReadOnlyProperty(); }
    public final Duration getCurrentTime() { return web_currentTime.get(); }
    public final ReadOnlyObjectProperty<Duration> totalDurationProperty() { return web_totalDuration.getReadOnlyProperty(); }
    public final Duration getTotalDuration() { return web_totalDuration.get(); }
    public final ReadOnlyObjectProperty<MediaException> errorProperty() { return web_error.getReadOnlyProperty(); }
    public final MediaException getError() { return web_error.get(); }
    public final ObjectProperty<Runnable> onReadyProperty() { return web_onReady; }
    public final void setOnReady(Runnable value) { web_onReady.set(value); }
    public final Runnable getOnReady() { return web_onReady.get(); }
    public final ObjectProperty<Runnable> onPlayingProperty() { return web_onPlaying; }
    public final void setOnPlaying(Runnable value) { web_onPlaying.set(value); }
    public final Runnable getOnPlaying() { return web_onPlaying.get(); }
    public final ObjectProperty<Runnable> onPausedProperty() { return web_onPaused; }
    public final void setOnPaused(Runnable value) { web_onPaused.set(value); }
    public final Runnable getOnPaused() { return web_onPaused.get(); }
    public final ObjectProperty<Runnable> onStoppedProperty() { return web_onStopped; }
    public final void setOnStopped(Runnable value) { web_onStopped.set(value); }
    public final Runnable getOnStopped() { return web_onStopped.get(); }
    public final ObjectProperty<Runnable> onEndOfMediaProperty() { return web_onEndOfMedia; }
    public final void setOnEndOfMedia(Runnable value) { web_onEndOfMedia.set(value); }
    public final Runnable getOnEndOfMedia() { return web_onEndOfMedia.get(); }
    public final ObjectProperty<Runnable> onErrorProperty() { return web_onError; }
    public final void setOnError(Runnable value) { web_onError.set(value); }
    public final Runnable getOnError() { return web_onError.get(); }
}
