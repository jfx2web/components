package javafx.scene.media;

/** Why a {@link MediaPlayer} cannot play: the media is bad, or the browser refused. */
public class MediaException extends RuntimeException {
    MediaException(String message) { super(message); }
}
