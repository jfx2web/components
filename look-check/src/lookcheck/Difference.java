package lookcheck;

import java.awt.image.BufferedImage;

/** Two pictures compared with their drawn content aligned at the top left. */
record Difference(int dw, int dh, double[] mean, int[] max, double share, boolean backgrounds, BufferedImage image) {

    /** x, y, width, height of everything that is not the colour of the top left pixel. */
    static int[] content(BufferedImage img) {
        int bg = img.getRGB(0, 0), x0 = img.getWidth(), y0 = img.getHeight(), x1 = -1, y1 = -1;
        for (var y = 0; y < img.getHeight(); y++)
            for (var x = 0; x < img.getWidth(); x++)
                if (distance(img.getRGB(x, y), bg) > 2) {
                    x0 = Math.min(x0, x);
                    y0 = Math.min(y0, y);
                    x1 = Math.max(x1, x);
                    y1 = Math.max(y1, y);
                }
        return x1 < 0 ? new int[]{0, 0, 0, 0} : new int[]{x0, y0, x1 - x0 + 1, y1 - y0 + 1};
    }

    static int channel(int rgb, int c) { return rgb >> (16 - 8 * c) & 255; }

    static int distance(int a, int b) {
        var d = 0;
        for (var c = 0; c < 3; c++) d = Math.max(d, Math.abs(channel(a, c) - channel(b, c)));
        return d;
    }

    static int at(BufferedImage img, int[] box, int x, int y) {
        return x < box[2] && y < box[3] ? img.getRGB(box[0] + x, box[1] + y) : img.getRGB(0, 0);
    }

    static Difference of(BufferedImage ref, BufferedImage web) {
        int[] a = content(ref), b = content(web);
        int w = Math.max(1, Math.max(a[2], b[2])), h = Math.max(1, Math.max(a[3], b[3]));
        var sum = new double[3];
        var max = new int[3];
        var over = 0;
        var diff = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (var y = 0; y < h; y++)
            for (var x = 0; x < w; x++) {
                int p = at(ref, a, x, y), q = at(web, b, x, y);
                for (var c = 0; c < 3; c++) {
                    var d = Math.abs(channel(p, c) - channel(q, c));
                    sum[c] += d;
                    max[c] = Math.max(max[c], d);
                }
                var d = distance(p, q);
                if (d > 24) over++;
                var grey = 255 - (255 - (channel(p, 0) + channel(p, 1) + channel(p, 2)) / 3) / 4;
                diff.setRGB(x, y, d > 24 ? 0xff0000 : d > 0 ? 0xffb000 : grey * 0x010101);
            }
        for (var c = 0; c < 3; c++) sum[c] /= w * h;
        return new Difference(b[2] - a[2], b[3] - a[3], sum, max, 100.0 * over / (w * h),
            distance(ref.getRGB(0, 0), web.getRGB(0, 0)) > 2, diff);
    }

    String line(String name) {
        return "%-26s size %+d x %+d px  mean %.1f/%.1f/%.1f  max %d/%d/%d  over24 %.1f%%%s".formatted(
            name, dw, dh, mean[0], mean[1], mean[2], max[0], max[1], max[2], share,
            backgrounds ? "  (background differs)" : "");
    }
}
