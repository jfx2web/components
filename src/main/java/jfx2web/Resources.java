package jfx2web;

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

    /** The same as a string, for {@code new Image(...)}. */
    public static String address(Class<?> type, String name) {
        if (name.startsWith("/")) return root + name.substring(1);
        var full = type.getName();
        var dot = full.lastIndexOf('.');
        return root + (dot < 0 ? "" : full.substring(0, dot + 1).replace('.', '/')) + name;
    }

    /** What {@code getResource} answers: only what code does with it in JavaFX. */
    public record Url(String address) {
        public String toExternalForm() { return address; }
        public java.net.URI toURI() throws java.net.URISyntaxException { return new java.net.URI(address); }
        @Override public String toString() { return address; }
    }
}
