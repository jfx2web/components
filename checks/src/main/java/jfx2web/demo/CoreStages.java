package jfx2web.demo;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;

/** A further stage: a window in the page. */
final class CoreStages {
    static Node build(Stage main) {
        var log = label("closed", "");
        var stage = new Stage();
        stage.setTitle("Second stage");
        var root = new Group(new Rectangle(0, 0, 200, 100));
        stage.setScene(new Scene(root, 200, 100, Color.web("#ffeecc")));
        var keep = new CheckBox("keep it open");
        keep.setId("keep");
        stage.setOnCloseRequest(e -> { if (keep.isSelected()) e.consume(); });
        stage.setOnHidden(e -> log.setText("hidden " + stage.isShowing()));
        var open = button("open", "open a stage", () -> {
            stage.initModality(Modality.NONE);
            stage.show();
            stage.setX(300);
            stage.setY(200);
        });
        return new HBox(8, open, keep, log);
    }
}
