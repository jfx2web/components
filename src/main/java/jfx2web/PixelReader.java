package jfx2web;

/** Reads an image's pixels. */
public interface PixelReader {
    /** 0xAARRGGBB, not premultiplied. */
    int getArgb(int x, int y);

    Color getColor(int x, int y);
}
