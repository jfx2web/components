package jfx2web.start;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Properties;

/** In the page: what desktop apps ask of Java itself and TeaVM's class library does not have yet. StartPlugin puts these in where they are missing. */
public final class JavaGaps {
    private JavaGaps() {}

    /** Properties.store(Writer, String), in the same form as its OutputStream sister. */
    public static void store(Properties of, Writer to, String comment) throws IOException {
        if (comment != null) to.write("#" + comment.replace("\n", "\n#") + "\n");
        for (var name : of.stringPropertyNames()) to.write(escaped(name, true) + "=" + escaped(of.getProperty(name), false) + "\n");
        to.flush();
    }

    private static String escaped(String text, boolean key) {
        var b = new StringBuilder();
        for (var i = 0; i < text.length(); i++) {
            var c = text.charAt(i);
            switch (c) {
                case ' ' -> b.append(key || i == 0 ? "\\ " : " ");
                case '\t' -> b.append("\\t");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\f' -> b.append("\\f");
                case '\\', '=', ':', '#', '!' -> b.append('\\').append(c);
                default -> b.append(c);
            }
        }
        return b.toString();
    }

    /** A page's files have no attributes: hidden, read-only and the like are not kept. */
    public static Path setAttribute(Path path, String attribute, Object value, LinkOption... options) { return path; }

    /** What a page may take, which the browser does not say: 2 GB is usual. */
    public static long maxMemory(Runtime of) { return 2L << 30; }

    /** What System.getProperty answers for the names that apps ask at their start, where TeaVM has none. */
    static void properties() {
        for (var each : new String[] {"os.name=Web", "os.arch=web", "os.version=1", "user.home=/", "user.dir=/", "user.name=user", "java.io.tmpdir=/tmp", "java.version=21", "java.vendor=TeaVM", "javafx.version=25", "javafx.runtime.version=25"}) {
            var is = each.indexOf('=');
            if (System.getProperty(each.substring(0, is)) == null) System.setProperty(each.substring(0, is), each.substring(is + 1));
        }
    }
}
