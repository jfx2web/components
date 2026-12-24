package jfx2web;

/** An image's pixels as ints in Java. */
final class Pixels implements PixelReader, PixelWriter {
    final int width, height;
    final int[] argb;
    /** Told on the first write after the last showing. */
    private final Runnable changed;

    Pixels(int width, int height, int[] argb, Runnable changed) {
        this.width = width;
        this.height = height;
        this.argb = argb;
        this.changed = changed;
    }

    private int at(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) throw new IndexOutOfBoundsException(x + ", " + y + " outside " + width + " x " + height);
        return y * width + x;
    }

    @Override public int getArgb(int x, int y) { return argb[at(x, y)]; }

    @Override
    public Color getColor(int x, int y) {
        var v = getArgb(x, y);
        return Color.rgb(v >> 16 & 255, v >> 8 & 255, v & 255, (v >>> 24) / 255.0);
    }

    @Override
    public void setArgb(int x, int y, int value) {
        argb[at(x, y)] = value;
        changed.run();
    }

    @Override
    public void setColor(int x, int y, Color c) {
        setArgb(x, y, byteOf(c.getOpacity()) << 24 | byteOf(c.getRed()) << 16 | byteOf(c.getGreen()) << 8 | byteOf(c.getBlue()));
    }

    private static int byteOf(double channel) { return (int) Math.round(channel * 255); }

    @Override
    public void setPixels(int x, int y, int w, int h, PixelReader reader, int sourceX, int sourceY) {
        for (var row = 0; row < h; row++) for (var col = 0; col < w; col++) setArgb(x + col, y + row, reader.getArgb(sourceX + col, sourceY + row));
    }
}
