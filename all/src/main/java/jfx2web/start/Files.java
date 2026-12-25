package jfx2web.start;

import java.io.InputStream;
import java.net.*;
import java.util.Locale;
import jfx2web.Resources;
import org.teavm.jso.JSBody;

/** In the page: a class's files, which lie beside the page under its package's path. */
public final class Files {
    private Files() {}

    public static URL url(Class<?> type, String name) { return url(Resources.address(type, name)); }

    public static InputStream stream(Class<?> type, String name) { return Resources.stream(type, name); }

    public static Locale locale(String tag) { return Resources.locale(tag); }

    /** The size of a picture, known by both its addresses. */
    public static void picture(String address, int width, int height) {
        Resources.picture(address, width, height);
        Resources.picture(url(address).toExternalForm(), width, height);
    }

    @JSBody(script = "return document.baseURI")
    private static native String base();

    private static URL url(String address) {
        try { return new URL(new URL(base()), address); } catch (MalformedURLException e) { throw new IllegalArgumentException(e); }
    }
}
