package jfx2web.demo;

import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import jfx2web.Live;
import jfx2web.Theme;

import static jfx2web.demo.Graphics2Parts.*;

import jfx2web.*;

/** Curves, area operations, stroke types, clips, transforms, text, effects, images and the shape animations, each at a known place. */
public final class Graphics2Main {
    public static void main(String[] args) {
        Theme.modena();
        var pane = new Pane();
        pane.setId("sheet");
        pane.setPrefSize(900, 720);
        Graphics2Parts.shapes(pane);
        Graphics2Parts.transforms(pane);
        Graphics2Text.add(pane);
        Graphics2Effects.add(pane);
        Graphics2Images.add(pane);
        Live.mount("app", new VBox(10, pane, Graphics2Motion.buttons(pane)));
    }
}
