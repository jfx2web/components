package lookcheck;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Compare refDir webDir outDir. It reports, it does not judge: the exit code is always 0. */
public class Compare {

    static TreeSet<String> names(Path dir) throws IOException {
        var names = new TreeSet<String>();
        if (Files.isDirectory(dir))
            try (var files = Files.newDirectoryStream(dir, "*.png")) {
                for (var f : files) names.add(f.getFileName().toString().replaceFirst("\\.png$", ""));
            }
        return names;
    }

    public static void main(String[] args) {
        try {
            run(Path.of(args[0]), Path.of(args[1]), Path.of(args[2]));
        } catch (Exception e) {
            System.out.println("compare failed: " + e);
        }
    }

    static void run(Path ref, Path web, Path out) throws IOException {
        for (var sub : List.of("ref", "web", "diff")) Files.createDirectories(out.resolve(sub));
        Set<String> refs = names(ref), webs = names(web);
        var page = new Page();
        for (var name : refs) {
            if (!webs.contains(name)) continue;
            var file = name + ".png";
            var d = Difference.of(ImageIO.read(ref.resolve(file).toFile()), ImageIO.read(web.resolve(file).toFile()));
            Files.copy(ref.resolve(file), out.resolve("ref").resolve(file), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(web.resolve(file), out.resolve("web").resolve(file), StandardCopyOption.REPLACE_EXISTING);
            ImageIO.write(d.image(), "png", out.resolve("diff").resolve(file).toFile());
            System.out.println(d.line(name));
            page.add(name, d.line(name));
        }
        var noWeb = new TreeSet<>(refs);
        noWeb.removeAll(webs);
        var noRef = new TreeSet<>(webs);
        noRef.removeAll(refs);
        var missing = List.of("missing on the web side (" + noWeb.size() + "): " + String.join(" ", noWeb),
            "missing on the reference side (" + noRef.size() + "): " + String.join(" ", noRef));
        missing.forEach(System.out::println);
        page.write(out.resolve("index.html"), missing);
    }
}
