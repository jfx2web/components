package jfx2web;

import javafx.beans.InvalidationListener;
import javafx.beans.property.*;

/** Shows an Image, fitted into fitWidth x fitHeight when they are set. */
public class ImageView extends Graphic {
    final ObjectProperty<Image> image = new SimpleObjectProperty<>(this, "image");
    final DoubleProperty fitWidth = number("fitWidth", 0), fitHeight = number("fitHeight", 0);
    final DoubleProperty x = number("x", 0), y = number("y", 0);
    final BooleanProperty preserveRatio = new SimpleBooleanProperty(this, "preserveRatio");
    /** Accepted and without effect: the browser always smooths. */
    final BooleanProperty smooth = new SimpleBooleanProperty(this, "smooth", true);
    private final InvalidationListener arrived = o -> redraw();

    public ImageView() {
        getStyleClass().add("image-view");
        preserveRatio.addListener(o -> redraw());
        image.addListener((o, was, now) -> {
            if (was != null) was.progress.removeListener(arrived);
            if (now != null) now.progress.addListener(arrived);
            redraw();
        });
    }

    public ImageView(Image image) {
        this();
        setImage(image);
    }

    public ImageView(String url) { this(new Image(url)); }

    @Override
    void draw() {
        Dom.clear(host);
        var picture = image.get();
        double[] size = { 0, 0 };
        if (picture != null && picture.getWidth() > 0) {
            size = Image.fit(picture.getWidth(), picture.getHeight(), fitWidth.get(), fitHeight.get(), preserveRatio.get());
            var img = Gfx.html(host, "img");
            Gfx.set(img, "src", picture.getUrl());
            Gfx.set(img, "alt", "");
            Gfx.set(img, "style", "display:block;width:" + size[0] + "px;height:" + size[1] + "px");
        }
        originX = x.get();
        originY = y.get();
        spanX = originX + size[0];
        spanY = originY + size[1];
    }

    public final ObjectProperty<Image> imageProperty() { return image; }
    public final Image getImage() { return image.get(); }
    public final void setImage(Image value) { image.set(value); }
    public final DoubleProperty fitWidthProperty() { return fitWidth; }
    public final double getFitWidth() { return fitWidth.get(); }
    public final void setFitWidth(double value) { fitWidth.set(value); }
    public final DoubleProperty fitHeightProperty() { return fitHeight; }
    public final double getFitHeight() { return fitHeight.get(); }
    public final void setFitHeight(double value) { fitHeight.set(value); }
    public final BooleanProperty preserveRatioProperty() { return preserveRatio; }
    public final boolean isPreserveRatio() { return preserveRatio.get(); }
    public final void setPreserveRatio(boolean value) { preserveRatio.set(value); }
    public final boolean isSmooth() { return smooth.get(); }
    public final void setSmooth(boolean value) { smooth.set(value); }
    public final void setX(double value) { x.set(value); }
    public final void setY(double value) { y.set(value); }
}
