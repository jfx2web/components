package jfx2web;

import org.teavm.jso.JSObject;

/** An image of its own pixels, written from Java. */
public class WritableImage extends Image {
    private boolean dirty;

    public WritableImage(int width, int height) {
        super(width, height);
        pixels = new Pixels(width, height, new int[width * height], this::touched);
    }

    public WritableImage(PixelReader reader, int width, int height) { this(reader, 0, 0, width, height); }

    public WritableImage(PixelReader reader, int x, int y, int width, int height) {
        this(width, height);
        pixels.setPixels(0, 0, width, height, reader, x, y);
    }

    private void touched() {
        if (dirty) return;
        dirty = true;
        Gfx.later(() -> {
            drawable();
            revision.set(revision.get() + 1);
        });
    }

    @Override
    public JSObject drawable() {
        if (dirty) {
            ImageCalls.write(element, pixels.argb);
            dirty = false;
        }
        return element;
    }

    public final PixelWriter getPixelWriter() { return pixels; }
}
