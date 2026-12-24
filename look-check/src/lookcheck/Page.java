package lookcheck;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** The index.html of a comparison: each picture at its own size and at 4x. */
class Page {
    final Map<String, String> sections = new LinkedHashMap<>();

    void add(String name, String line) { sections.put(name, line); }

    void write(Path file, List<String> missing) throws IOException {
        var html = new ArrayList<String>();
        html.add("<!doctype html><meta charset=\"utf-8\"><title>look-check</title>");
        html.add("<style>body{font:13px 'Segoe UI',sans-serif}figure{display:inline-block;margin:0 16px 8px 0;vertical-align:top}img{image-rendering:pixelated;border:1px solid #ccc}</style>");
        for (var m : missing) html.add("<p>" + m + "</p>");
        for (var section : sections.entrySet()) {
            html.add("<h3>" + section.getKey() + "</h3><pre>" + section.getValue() + "</pre>");
            for (var zoom : new int[]{1, 4}) {
                html.add("<div>");
                for (var kind : List.of("ref", "web", "diff")) {
                    var src = kind + "/" + section.getKey() + ".png";
                    var width = ImageIO.read(file.resolveSibling(src).toFile()).getWidth() * zoom;
                    html.add("<figure><img src=\"%s\" width=\"%d\"><figcaption>%s %dx</figcaption></figure>".formatted(src, width, kind, zoom));
                }
                html.add("</div>");
            }
        }
        Files.write(file, html);
    }
}
