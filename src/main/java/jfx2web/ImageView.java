package jfx2web;

import javafx.beans.InvalidationListener;
import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/** Shows an Image, or the viewport's part of it, fitted into fitWidth x fitHeight when they are set. */
public class ImageView extends Graphic {
    final ObjectProperty<Image> image = new SimpleObjectProperty<>(this, "image");
    final ObjectProperty<Rectangle2D> viewport = value("viewport", (Rectangle2D) null);
    final DoubleProperty fitWidth = number("fitWidth", 0), fitHeight = number("fitHeight", 0);
    final DoubleProperty x = number("x", 0), y = number("y", 0);
    final BooleanProperty preserveRatio = flag("preserveRatio", false);
    /** False shows the pixels as blocks when enlarged (image-rendering: pixelated). */
    final BooleanProperty smooth = flag("smooth", true);
    private final InvalidationListener arrived = o -> redraw();

    public ImageView() {
        getStyleClass().add("image-view");
        image.addListener((o, was, now) -> {
            if (was != null) {
                was.progress.removeListener(arrived);
                was.revision.removeListener(arrived);
            }
            if (now != null) {
                now.progress.addListener(arrived);
                now.revision.addListener(arrived);
                now.progress.get();
                now.revision.get();
            }
            redraw();
        });
    }

    public ImageView(Image image) {
        this();
        setImage(image);
    }

    public ImageView(String url) { this(new Image(url)); }

    /** The part of the image that is shown, in the image's coordinates. */
    private Rectangle2D part() {
        var v = viewport.get();
        var picture = image.get();
        return v != null && v.width() > 0 && v.height() > 0 || picture == null ? v : new Rectangle2D(0, 0, picture.getWidth(), picture.getHeight());
    }

    @Override
    protected double[] box() {
        var picture = image.get();
        double[] size = { 0, 0 };
        if (picture != null && picture.getWidth() > 0) size = Image.fit(part().width(), part().height(), fitWidth.get(), fitHeight.get(), preserveRatio.get());
        return new double[] { x.get(), y.get(), size[0], size[1] };
    }

    @Override
    protected void draw() {
        Dom.clear(host);
        var picture = image.get();
        var b = box();
        originX = b[0];
        originY = b[1];
        spanX = originX + b[2];
        spanY = originY + b[3];
        if (picture == null || b[2] <= 0) return;
        var v = part();
        var size = "width:" + b[2] + "px;height:" + b[3] + "px" + (smooth.get() ? "" : ";image-rendering:pixelated");
        if (picture.url == null) {
            var canvas = ImageCalls.canvas((int) v.width(), (int) v.height());
            double w = picture.getWidth(), h = picture.getHeight();
            ImageCalls.draw(canvas, picture.drawable(), v.minX() / w, v.minY() / h, v.width() / w, v.height() / h);
            Gfx.set(canvas, "style", "display:block;" + size);
            Dom.append(host, canvas);
        } else if (viewport.get() == null) {
            img(host, picture, "display:block;" + size);
        } else {
            var window = Gfx.html(host, "span");
            Gfx.set(window, "style", "display:block;position:relative;overflow:hidden;" + size);
            double sx = b[2] / v.width(), sy = b[3] / v.height();
            img(window, picture, "position:absolute;max-width:none;left:" + -v.minX() * sx + "px;top:" + -v.minY() * sy + "px;width:" + picture.getWidth() * sx
                + "px;height:" + picture.getHeight() * sy + "px");
        }
    }

    private static void img(JSObject into, Image picture, String style) {
        var img = Gfx.html(into, "img");
        Gfx.set(img, "src", picture.url);
        Gfx.set(img, "alt", "");
        Gfx.set(img, "draggable", "false");
        Gfx.set(img, "style", style);
    }

    public final ObjectProperty<Image> imageProperty() { return image; }
    public final Image getImage() { return image.get(); }
    public final void setImage(Image value) { image.set(value); }
    public final ObjectProperty<Rectangle2D> viewportProperty() { return viewport; }
    public final Rectangle2D getViewport() { return viewport.get(); }
    public final void setViewport(Rectangle2D value) { viewport.set(value); }
    public final DoubleProperty fitWidthProperty() { return fitWidth; }
    public final double getFitWidth() { return fitWidth.get(); }
    public final void setFitWidth(double value) { fitWidth.set(value); }
    public final DoubleProperty fitHeightProperty() { return fitHeight; }
    public final double getFitHeight() { return fitHeight.get(); }
    public final void setFitHeight(double value) { fitHeight.set(value); }
    public final BooleanProperty preserveRatioProperty() { return preserveRatio; }
    public final boolean isPreserveRatio() { return preserveRatio.get(); }
    public final void setPreserveRatio(boolean value) { preserveRatio.set(value); }
    public final BooleanProperty smoothProperty() { return smooth; }
    public final boolean isSmooth() { return smooth.get(); }
    public final void setSmooth(boolean value) { smooth.set(value); }
    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
