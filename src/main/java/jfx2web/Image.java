package jfx2web;

import java.io.IOException;
import java.io.InputStream;
import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/**
 * A picture, decoded by the browser in the background. From a stream, and from a URL of a page served over http, its
 * width and height are known at once (read from
 * the file's header); from another URL they are 0 until it has arrived, whatever {@code backgroundLoading} says: a browser
 * cannot wait. Pixels can be read once it has arrived.
 */
public class Image {
    final String url;
    JSObject element;
    final double requestedWidth, requestedHeight;
    final boolean preserveRatio;
    final ReadOnlyDoubleWrapper width = new ReadOnlyDoubleWrapper(this, "width");
    final ReadOnlyDoubleWrapper height = new ReadOnlyDoubleWrapper(this, "height");
    final ReadOnlyDoubleWrapper progress = new ReadOnlyDoubleWrapper(this, "progress");
    final ReadOnlyBooleanWrapper error = new ReadOnlyBooleanWrapper(this, "error");
    /** Counts the showings of written pixels. */
    final IntegerProperty revision = new SimpleIntegerProperty();
    Pixels pixels;

    public Image(String url) { this(url, 0, 0, false, true); }

    public Image(String url, boolean backgroundLoading) { this(url); }

    /** A requested size of 0 means the picture's own; smooth is accepted and without effect (see ImageView's). */
    public Image(String url, double requestedWidth, double requestedHeight, boolean preserveRatio, boolean smooth) {
        this.url = url;
        this.requestedWidth = requestedWidth;
        this.requestedHeight = requestedHeight;
        this.preserveRatio = preserveRatio;
        var known = ImageCalls.size(url);
        var start = known == null ? ImageCalls.head(url) : null;
        if (known != null) size(known[0], known[1]);
        else if (start != null) {
            var bytes = new byte[start.length()];
            for (var i = 0; i < bytes.length; i++) bytes[i] = (byte) start.charAt(i);
            var header = ImageCalls.header(bytes);
            size((int) header[1], (int) header[2]);
        }
        load(url);
    }

    public Image(String url, double requestedWidth, double requestedHeight, boolean preserveRatio, boolean smooth, boolean backgroundLoading) {
        this(url, requestedWidth, requestedHeight, preserveRatio, smooth);
    }

    public Image(InputStream in) { this(in, 0, 0, false, true); }

    public Image(InputStream in, double requestedWidth, double requestedHeight, boolean preserveRatio, boolean smooth) {
        this.requestedWidth = requestedWidth;
        this.requestedHeight = requestedHeight;
        this.preserveRatio = preserveRatio;
        byte[] bytes;
        try {
            bytes = in.readAllBytes();
        } catch (IOException | NullPointerException e) {
            url = "";
            error.set(true);
            return;
        }
        var header = ImageCalls.header(bytes);
        url = ImageCalls.blobUrl(bytes, (String) header[0]);
        size((int) header[1], (int) header[2]);
        load(url);
    }

    /** For WritableImage: the canvas is the picture. */
    Image(int width, int height) {
        url = null;
        requestedWidth = width;
        requestedHeight = height;
        preserveRatio = false;
        element = ImageCalls.canvas(width, height);
        size(width, height);
        progress.set(1);
    }

    private void load(String from) {
        element = ImageCalls.load(from, this::loaded, () -> error.set(true));
    }

    private void loaded() {
        size(ImageCalls.natural(element, "naturalWidth"), ImageCalls.natural(element, "naturalHeight"));
        progress.set(1);
    }

    private void size(double naturalWidth, double naturalHeight) {
        if (naturalWidth <= 0 || naturalHeight <= 0) return;
        var size = fit(naturalWidth, naturalHeight, requestedWidth, requestedHeight, preserveRatio);
        width.set(size[0]);
        height.set(size[1]);
    }

    /** JavaFX's fitting of a picture into a box; 0 leaves that side free. */
    static double[] fit(double width, double height, double fitWidth, double fitHeight, boolean preserveRatio) {
        if (!preserveRatio || width <= 0 || height <= 0) return new double[] { fitWidth > 0 ? fitWidth : width, fitHeight > 0 ? fitHeight : height };
        var scale = fitWidth > 0 ? fitWidth / width : Double.MAX_VALUE;
        if (fitHeight > 0) scale = Math.min(scale, fitHeight / height);
        if (scale == Double.MAX_VALUE) scale = 1;
        return new double[] { width * scale, height * scale };
    }

    /** Null until the picture has arrived, and if it could not be loaded. */
    public final PixelReader getPixelReader() {
        if (pixels == null && progress.get() == 1 && url != null && !error.get()) {
            int w = (int) getWidth(), h = (int) getHeight();
            var canvas = ImageCalls.canvas(w, h);
            ImageCalls.draw(canvas, element, 0, 0, 1, 1);
            pixels = new Pixels(w, h, ImageCalls.read(canvas), () -> { });
        }
        return pixels;
    }

    /** The img or canvas element with the picture as it is now, to draw it on a canvas of one's own. */
    public JSObject drawable() { return element; }

    public final String getUrl() { return url; }
    public final ReadOnlyDoubleProperty widthProperty() { return width.getReadOnlyProperty(); }
    public final double getWidth() { return width.get(); }
    public final ReadOnlyDoubleProperty heightProperty() { return height.getReadOnlyProperty(); }
    public final double getHeight() { return height.get(); }
    public final ReadOnlyDoubleProperty progressProperty() { return progress.getReadOnlyProperty(); }
    public final double getProgress() { return progress.get(); }
    public final ReadOnlyBooleanProperty errorProperty() { return error.getReadOnlyProperty(); }
    public final boolean isError() { return error.get(); }
}
