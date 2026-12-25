package javafx.scene.media;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.util.Duration;

/** A sound or video to play, by its URL (http, https, data, blob, or a relative path). Its duration and size are known once a {@link MediaPlayer} is ready. */
public final class Media {
    final String source;
    final ReadOnlyObjectWrapper<Duration> duration = new ReadOnlyObjectWrapper<>(this, "duration", Duration.UNKNOWN);
    final ReadOnlyIntegerWrapper width = new ReadOnlyIntegerWrapper(this, "width");
    final ReadOnlyIntegerWrapper height = new ReadOnlyIntegerWrapper(this, "height");

    public Media(String source) {
        if (source == null) throw new NullPointerException("source");
        this.source = source;
    }

    public String getSource() { return source; }
    public ReadOnlyObjectProperty<Duration> durationProperty() { return duration.getReadOnlyProperty(); }
    public Duration getDuration() { return duration.get(); }
    public ReadOnlyIntegerProperty widthProperty() { return width.getReadOnlyProperty(); }
    public int getWidth() { return width.get(); }
    public ReadOnlyIntegerProperty heightProperty() { return height.getReadOnlyProperty(); }
    public int getHeight() { return height.get(); }
}
