package jfx2web.demo;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import static jfx2web.demo.Graphics2Parts.at;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import jfx2web.*;

/** A picture from a stream, a viewport of it, written pixels and a canvas showing them. */
final class Graphics2Images {
    private Graphics2Images() {}

    /** 40 x 20: the left half red, the right half blue. */
    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAACgAAAAUCAIAAABwJOjsAAAAKUlEQVR42u3NsQkAMAzAMP//dAo5IWsFXo2autb128BgMBgMBoN/gZsHYO0dDqZ1nOIAAAAASUVORK5CYII=";

    static Image picture;
    static WritableImage written;

    static void add(Pane pane) {
        picture = new Image(new ByteArrayInputStream(Base64.getDecoder().decode(PNG)));
        // known before the browser has decoded it
        at(pane, "size", 10, 500, new Label((int) picture.getWidth() + "x" + (int) picture.getHeight()));
        at(pane, "whole", 80, 500, new ImageView(picture));
        var part = new ImageView(picture);
        part.setViewport(new Rectangle2D(20, 0, 10, 10));
        part.setFitWidth(30);
        part.setFitHeight(30);
        at(pane, "part", 140, 500, part);
        var sized = new ImageView(new Image(new ByteArrayInputStream(Base64.getDecoder().decode(PNG)), 100, 100, true, true));
        at(pane, "sized", 190, 500, sized);
        written = new WritableImage(30, 30);
        var pen = written.getPixelWriter();
        for (var y = 0; y < 30; y++) for (var x = 0; x < 30; x++) pen.setColor(x, y, x < 15 ? Color.rgb(0, 200, 0) : Color.rgb(200, 0, 200));
        at(pane, "written", 310, 500, new ImageView(written));
        var canvas = new Canvas(30, 30);
        canvas.getGraphicsContext2D().drawImage(written, 0, 0);
        at(pane, "drawn", 350, 500, canvas);
    }
}
