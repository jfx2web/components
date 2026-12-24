package jfx2web.css;

import java.nio.file.*;
import jfx2web.modena.*;

/** Writes target/modena.fx.css, target/modena.web.css and target/look.html (src/test/look/*.html, one file per control, in one page): main(), not a test. Argument: a base colour. */
class PrintSheets {
    public static void main(String[] args) throws Exception {
        var palette = args.length == 0 ? Palette.MODENA : Palette.of(args[0], "#0096c9", "#039ed3");
        var sheet = Modena.everything();
        var web = Sheet.root(palette) + sheet.web(palette);
        Files.writeString(Path.of("target/modena.fx.css"), sheet.fx());
        Files.writeString(Path.of("target/modena.web.css"), web);
        var page = new StringBuilder("<!doctype html><meta charset=\"utf-8\"><style>\n" + web + "[data-specimen] { display: table; margin: 30px }\n</style><body class=\"root\">\n");
        try (var files = Files.newDirectoryStream(Path.of("src/test/look"), "*.html")) { for (var f : files) page.append(Files.readString(f)); }
        // each specimen starts on a whole pixel, as a JavaFX snapshot does; otherwise its edges are smeared by where it happens to sit
        page.append("<script>for (const e of document.querySelectorAll('[data-specimen]')) { const b = e.getBoundingClientRect(), y = b.top + scrollY; e.style.position = 'relative'; e.style.top = (Math.round(y) - y) + 'px'; }</script>\n");
        Files.writeString(Path.of("target/look.html"), page);
    }
}
