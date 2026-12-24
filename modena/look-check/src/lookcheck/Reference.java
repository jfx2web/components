package lookcheck;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javax.imageio.ImageIO;

/** Reference outDir [userAgent.css [baseColour]] */
public class Reference {
    static final int MARGIN = 10;

    public static void main(String[] args) throws Exception {
        var out = Files.createDirectories(Path.of(args[0]));
        var css = args.length > 1 && !args[1].isEmpty() ? Path.of(args[1]).toAbsolutePath() : null;
        if (css != null && !Files.isRegularFile(css)) throw new IOException("no such stylesheet: " + css);
        var style = "-fx-font: 12px \"Segoe UI\";" + (args.length > 2 && !args[2].isEmpty() ? " -fx-base: " + args[2] + ";" : "");

        var done = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                if (css != null) Application.setUserAgentStylesheet(css.toUri().toString());
                draw(out, style);
                done.complete(null);
            } catch (Throwable t) {
                done.completeExceptionally(t);
            }
        });
        try {
            done.get();
        } finally {
            Platform.exit();
        }
    }

    static void draw(Path out, String style) throws IOException {
        var json = new ArrayList<String>();
        for (var s : Specimens.all()) {
            var image = snapshot(s.node(), style);
            int w = (int) image.getWidth(), h = (int) image.getHeight();
            var png = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            var pixels = image.getPixelReader();
            for (var y = 0; y < h; y++)
                for (var x = 0; x < w; x++) png.setRGB(x, y, pixels.getArgb(x, y));
            ImageIO.write(png, "png", out.resolve(s.name() + ".png").toFile());
            json.add("  {\"name\": \"%s\", \"width\": %d, \"height\": %d}".formatted(s.name(), w, h));
        }
        Files.writeString(out.resolve("specimens.json"), "[\n" + String.join(",\n", json) + "\n]\n");
        System.out.println(json.size() + " specimens in " + out);
    }

    /** No window is shown, so nothing takes the focus and only the forced states are seen. */
    static WritableImage snapshot(Node node, String style) {
        var root = new StackPane(node);
        root.setPadding(new Insets(MARGIN));
        root.setStyle(style);
        new Scene(root);
        root.applyCss();
        root.layout();
        root.applyCss();
        double w = Math.ceil(root.prefWidth(-1)), h = Math.ceil(root.prefHeight(-1));
        root.resize(w, h);
        root.layout();
        var params = new SnapshotParameters();
        params.setViewport(new Rectangle2D(0, 0, w, h));
        return root.snapshot(params, null);
    }
}
