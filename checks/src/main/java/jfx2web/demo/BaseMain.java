package jfx2web.demo;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import jfx2web.Theme;

import javafx.util.Duration;
import jfx2web.*;

/** What every node has: events, drag and drop, looks, animation, and the window, written as a JavaFX application. */
public final class BaseMain extends Application {
    public static void main(String[] args) { launch(BaseMain::new, args); }

    @Override
    public void start(Stage stage) {
        // no stylesheet of the page: modena draws the controls, so the progress controls look as in JavaFX
        Theme.modena();
        var page = new VBox(10);
        page.setId("page");
        page.setPadding(new Insets(16));
        var scene = new Scene(page, 700, 600);
        scene.getStylesheets().add(".zone{background:#e8eef7;padding:8px;border:1px solid #9ab;min-height:30px}"
            + ".tile{display:inline-block;width:60px;height:40px;background:#3d8fd9} .row{min-height:44px}");
        page.getChildren().addAll(BaseEvents.build(scene), BaseDrag.build(), BaseLooks.build(), BaseMoves.build(), BaseTree.build());
        stage.setTitle("Foundation: jfx2web");
        stage.setScene(scene);
        stage.show();
        page.getChildren().add(button("blink", "close and show", () -> {
            stage.close();
            Platform.runLater(stage::show);
        }));
        var later = label("later", "not yet");
        page.getChildren().add(later);
        Platform.runLater(() -> later.setText("ran later " + Platform.isFxApplicationThread() + " " + (later.getScene() == scene)));
    }

    static Label label(String id, String text) {
        var l = new Label(text);
        l.setId(id);
        return l;
    }

    static Button button(String id, String text, Runnable action) {
        var b = new Button(text);
        b.setId(id);
        b.setOnAction(e -> action.run());
        return b;
    }

    static Pane box(String id, String styleClass, Node... children) {
        var p = new HBox(8, children);
        p.setId(id);
        p.getStyleClass().add(styleClass);
        return p;
    }

    static Duration millis(double ms) { return Duration.millis(ms); }
}
