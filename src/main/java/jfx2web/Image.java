package jfx2web;

import javafx.beans.property.*;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** A picture from a URL, loaded by the browser in the background: width and height are 0 until it has arrived. */
public final class Image {
    final String url;
    final JSObject element;
    final double requestedWidth, requestedHeight;
    final boolean preserveRatio;
    final ReadOnlyDoubleWrapper width = new ReadOnlyDoubleWrapper(this, "width");
    final ReadOnlyDoubleWrapper height = new ReadOnlyDoubleWrapper(this, "height");
    final ReadOnlyDoubleWrapper progress = new ReadOnlyDoubleWrapper(this, "progress");
    final ReadOnlyBooleanWrapper error = new ReadOnlyBooleanWrapper(this, "error");

    public Image(String url) { this(url, 0, 0, false, true); }

    /** A requested size of 0 means the picture's own; smooth is accepted and without effect. */
    public Image(String url, double requestedWidth, double requestedHeight, boolean preserveRatio, boolean smooth) {
        this.url = url;
        this.requestedWidth = requestedWidth;
        this.requestedHeight = requestedHeight;
        this.preserveRatio = preserveRatio;
        element = load(url, this::loaded, () -> error.set(true));
    }

    private void loaded() {
        var size = fit(natural(element, "naturalWidth"), natural(element, "naturalHeight"), requestedWidth, requestedHeight, preserveRatio);
        width.set(size[0]);
        height.set(size[1]);
        progress.set(1);
    }

    /** JavaFX's fitting of a picture into a box; 0 leaves that side free. */
    static double[] fit(double width, double height, double fitWidth, double fitHeight, boolean preserveRatio) {
        if (!preserveRatio || width <= 0 || height <= 0) return new double[] { fitWidth > 0 ? fitWidth : width, fitHeight > 0 ? fitHeight : height };
        var scale = fitWidth > 0 ? fitWidth / width : Double.MAX_VALUE;
        if (fitHeight > 0) scale = Math.min(scale, fitHeight / height);
        if (scale == Double.MAX_VALUE) scale = 1;
        return new double[] { width * scale, height * scale };
    }

    @JSFunctor
    interface Done extends JSObject {
        void run();
    }

    @JSBody(params = {"url", "ok", "failed"}, script = "var picture = new Image(); picture.onload = function () { ok(); }; picture.onerror = function () { failed(); }; picture.src = url; return picture;")
    private static native JSObject load(String url, Done ok, Done failed);

    @JSBody(params = {"i", "p"}, script = "return i[p];")
    private static native double natural(JSObject i, String p);

    public String getUrl() { return url; }
    public ReadOnlyDoubleProperty widthProperty() { return width.getReadOnlyProperty(); }
    public double getWidth() { return width.get(); }
    public ReadOnlyDoubleProperty heightProperty() { return height.getReadOnlyProperty(); }
    public double getHeight() { return height.get(); }
    public ReadOnlyDoubleProperty progressProperty() { return progress.getReadOnlyProperty(); }
    public double getProgress() { return progress.get(); }
    public ReadOnlyBooleanProperty errorProperty() { return error.getReadOnlyProperty(); }
    public boolean isError() { return error.get(); }
}
