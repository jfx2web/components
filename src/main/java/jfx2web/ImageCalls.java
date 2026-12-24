package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSByRef;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** Pictures in the browser: loading, blob URLs, canvas pixels; and the size a file's header states. */
final class ImageCalls {
    private ImageCalls() {}

    @JSFunctor
    interface Done extends JSObject {
        void run();
    }

    @JSBody(params = {"url", "ok", "failed"}, script = "var picture = new Image(); picture.onload = function () { ok(); }; picture.onerror = function () { failed(); }; picture.src = url; return picture;")
    static native JSObject load(String url, Done ok, Done failed);

    private static java.util.Map<String, int[]> sizes;

    static void size(String url, int width, int height) {
        if (sizes == null) sizes = new java.util.HashMap<>();
        sizes.put(url, new int[] { width, height });
    }

    /** Null when nobody told it. */
    static int[] size(String url) { return sizes == null ? null : sizes.get(url); }

    /** The file's first bytes, enough for an image's header; null as for {@link #read}. */
    static String head(String url) {
        var all = read(url);
        return all == null || all.length() < 200000 ? all : all.substring(0, 200000);
    }

    /** The file's bytes, one per character, read before returning; null on a file: page, another origin or a failure. */
    @JSBody(params = {"url"}, script = "if (location.protocol !== 'http:' && location.protocol !== 'https:' || url.indexOf('data:') === 0 || url.indexOf('blob:') === 0) return null; "
        + "try { var asked = new XMLHttpRequest(); asked.open('GET', url, false); asked.overrideMimeType('text/plain; charset=x-user-defined'); asked.send(); "
        + "return asked.status === 200 ? asked.responseText : null; } catch (e) { return null; }")
    static native String read(String url);

    @JSBody(params = {"bytes", "type"}, script = "return URL.createObjectURL(new Blob([bytes], {type: type}));")
    static native String blobUrl(@JSByRef byte[] bytes, String type);

    @JSBody(params = {"i", "p"}, script = "return i[p];")
    static native double natural(JSObject i, String p);

    @JSBody(params = {"w", "h"}, script = "var made = document.createElement('canvas'); made.width = w; made.height = h; return made;")
    static native JSObject canvas(int w, int h);

    /** Draws a part of a picture or canvas over the whole of a canvas. */
    @JSBody(params = {"canvas", "source", "x", "y", "w", "h"}, script = "var pen = canvas.getContext('2d'); pen.clearRect(0, 0, canvas.width, canvas.height); "
        + "var sx = (source.naturalWidth || source.width), sy = (source.naturalHeight || source.height); if (sx && sy) pen.drawImage(source, x * sx, y * sy, w * sx, h * sy, 0, 0, canvas.width, canvas.height);")
    static native void draw(JSObject canvas, JSObject source, double x, double y, double w, double h);

    @JSBody(params = {"canvas"}, script = "var d = canvas.getContext('2d').getImageData(0, 0, canvas.width, canvas.height).data, out = new Array(d.length / 4); "
        + "for (var i = 0, j = 0; i < out.length; i++, j += 4) out[i] = d[j + 3] << 24 | d[j] << 16 | d[j + 1] << 8 | d[j + 2]; return out;")
    static native int[] read(JSObject canvas);

    @JSBody(params = {"canvas", "argb"}, script = "var pen = canvas.getContext('2d'), made = pen.createImageData(canvas.width, canvas.height), d = made.data; "
        + "for (var i = 0, j = 0; i < argb.length; i++, j += 4) { var v = argb[i]; d[j] = v >>> 16 & 255; d[j + 1] = v >>> 8 & 255; d[j + 2] = v & 255; d[j + 3] = v >>> 24; } "
        + "pen.putImageData(made, 0, 0);")
    static native void write(JSObject canvas, int[] argb);

    /** The type and size of a PNG, GIF, BMP or JPEG file; width 0 where the header is none of these. */
    static Object[] header(byte[] b) {
        if (b.length > 24 && u(b, 0) == 0x89 && b[1] == 'P') return new Object[] { "image/png", big(b, 18), big(b, 22) };
        if (b.length > 10 && b[0] == 'G' && b[1] == 'I') return new Object[] { "image/gif", u(b, 6) | u(b, 7) << 8, u(b, 8) | u(b, 9) << 8 };
        if (b.length > 26 && b[0] == 'B' && b[1] == 'M') return new Object[] { "image/bmp", u(b, 18) | u(b, 19) << 8, u(b, 22) | u(b, 23) << 8 };
        if (b.length > 4 && u(b, 0) == 0xFF && u(b, 1) == 0xD8) for (var at = 2; at + 9 < b.length;) {
            if (u(b, at) != 0xFF) break;
            var marker = u(b, at + 1);
            if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC) return new Object[] { "image/jpeg", big(b, at + 7), big(b, at + 5) };
            at += marker == 0xFF ? 1 : marker >= 0xD0 && marker <= 0xD9 || marker == 0x01 ? 2 : 2 + big(b, at + 2);
        }
        var svg = b.length > 4 && b[0] == '<';
        return new Object[] { svg ? "image/svg+xml" : "", 0, 0 };
    }

    private static int u(byte[] b, int at) { return b[at] & 255; }
    private static int big(byte[] b, int at) { return u(b, at) << 8 | u(b, at + 1); }
}
