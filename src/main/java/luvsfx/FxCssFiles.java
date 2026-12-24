package luvsfx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The build step for an app's stylesheets: {@code FxCssFiles <from> <to>} writes every .css file under a folder as web CSS
 * to the same place under another (the same folder rewrites them in place). What it cannot translate it names.
 */
public final class FxCssFiles {
    private FxCssFiles() {}

    public static void main(String[] args) throws IOException {
        var from = Path.of(args[0]);
        var to = Path.of(args[1]);
        try (var files = Files.walk(from)) {
            for (var file : files.filter(f -> f.toString().endsWith(".css")).toList()) {
                var name = from.relativize(file);
                var web = FxCss.sheet(Files.readString(file), Palette.MODENA, what -> System.out.println("warning: " + name + ": no web form for " + what));
                var out = to.resolve(name);
                Files.createDirectories(out.getParent());
                Files.writeString(out, web);
            }
        }
    }
}
