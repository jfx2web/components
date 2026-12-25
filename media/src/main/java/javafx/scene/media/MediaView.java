package javafx.scene.media;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Dom;

import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** Shows a player's video. The player has one element, so one view at a time shows it: the last one given it. */
public class MediaView extends Node {
    final ObjectProperty<MediaPlayer> mediaPlayer = new SimpleObjectProperty<>(this, "mediaPlayer");
    final DoubleProperty fitWidth = new SimpleDoubleProperty(this, "fitWidth");
    final DoubleProperty fitHeight = new SimpleDoubleProperty(this, "fitHeight");
    final BooleanProperty preserveRatio = new SimpleBooleanProperty(this, "preserveRatio", true);
    private JSObject box;

    public MediaView() {
        getStyleClass().add("media-view");
        mediaPlayer.addListener((o, was, now) -> show());
        fitWidth.addListener((o, was, now) -> size());
        fitHeight.addListener((o, was, now) -> size());
        preserveRatio.addListener((o, was, now) -> size());
    }

    public MediaView(MediaPlayer player) {
        this();
        setMediaPlayer(player);
    }

    @Override protected String web_naturalDisplay() { return "inline-block"; }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(Bind.element("view", el -> {
            box = el;
            show();
        }));
    }

    private void show() {
        if (box == null) return;
        Dom.clear(box);
        if (getMediaPlayer() == null) return;
        size();
        Dom.append(box, getMediaPlayer().element);
    }

    private void size() {
        if (getMediaPlayer() == null) return;
        var el = getMediaPlayer().element;
        Dom.style(el, "display", "block");
        Dom.style(el, "width", getFitWidth() > 0 ? getFitWidth() + "px" : null);
        Dom.style(el, "height", getFitHeight() > 0 ? getFitHeight() + "px" : null);
        Dom.style(el, "object-fit", isPreserveRatio() ? "contain" : "fill");
    }

    public final ObjectProperty<MediaPlayer> mediaPlayerProperty() { return mediaPlayer; }
    public final MediaPlayer getMediaPlayer() { return mediaPlayer.get(); }
    public final void setMediaPlayer(MediaPlayer value) { mediaPlayer.set(value); }
    public final DoubleProperty fitWidthProperty() { return fitWidth; }
    public final double getFitWidth() { return fitWidth.get(); }
    public final void setFitWidth(double value) { fitWidth.set(value); }
    public final DoubleProperty fitHeightProperty() { return fitHeight; }
    public final double getFitHeight() { return fitHeight.get(); }
    public final void setFitHeight(double value) { fitHeight.set(value); }
    public final BooleanProperty preserveRatioProperty() { return preserveRatio; }
    public final boolean isPreserveRatio() { return preserveRatio.get(); }
    public final void setPreserveRatio(boolean value) { preserveRatio.set(value); }
}
