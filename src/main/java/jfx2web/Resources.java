package jfx2web;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Locale;

/**
 * Files that JavaFX code finds beside its classes ({@code getResource}), here files served beside the page under the
 * class's package path. The build copies them there. Whether a file exists is known only when the browser asks for it.
 * Ensemble's {@code rewrite.mjs} turns {@code X.class.getResource(name)} into {@code Resources.url(X.class, name)}.
 */
public final class Resources {
    private static String root = "";

    private Resources() {}

    /** The folder, relative to the page, under which the package folders are: "" or ending in a slash. */
    public static void setRoot(String folder) { root = folder; }

    public static Url url(Class<?> type, String name) { return new Url(address(type, name)); }

    /**
     * The size of a picture, told by a build that knows its files. An {@link Image} of this address has its width and
     * height at once; without this the page stands still while the file is read for them.
     */
    public static void picture(String address, int width, int height) { ImageCalls.size(address, width, height); }

    /** The same as a string, for {@code new Image(...)}. */
    public static String address(Class<?> type, String name) {
        if (name.startsWith("/")) return root + name.substring(1);
        var full = type.getName();
        var dot = full.lastIndexOf('.');
        return root + (dot < 0 ? "" : full.substring(0, dot + 1).replace('.', '/')) + name;
    }

    /** The file's bytes, read before returning; null where there is none, and on a file: page. */
    public static InputStream stream(Class<?> type, String name) {
        var text = ImageCalls.read(address(type, name));
        if (text == null) return null;
        var bytes = new byte[text.length()];
        for (var i = 0; i < bytes.length; i++) bytes[i] = (byte) text.charAt(i);
        return new ByteArrayInputStream(bytes);
    }

    /** Locale.forLanguageTag, which TeaVM's class library lacks: language and country. */
    public static Locale locale(String tag) {
        var parts = tag.split("-");
        var country = parts[parts.length - 1];
        return new Locale(parts[0], parts.length > 1 && country.length() == 2 ? country : "");
    }

    /** What {@code getResource} answers: only what code does with it in JavaFX. */
    public record Url(String address) {
        public String toExternalForm() { return address; }
        public java.net.URI toURI() throws java.net.URISyntaxException { return new java.net.URI(address); }
        @Override public String toString() { return address; }
    }
}
