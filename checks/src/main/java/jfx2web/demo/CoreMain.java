package jfx2web.demo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import jfx2web.Theme;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;

/** Group, a Region, Parent and computed size of one's own, the sizes Java asks for, a further stage, Task and Service. */
public final class CoreMain extends Application {
    public static void main(String[] args) { launch(CoreMain::new, args); }

    @Override
    public void start(Stage stage) {
        Theme.modena();
        var page = new VBox(10, CoreNodes.build(), CoreTasks.build(), CoreStages.build(stage));
        page.setPadding(new Insets(10));
        stage.setTitle("Core: jfx2web");
        stage.setScene(new Scene(page, 700, 600, Color.web("#fafafa")));
        stage.show();
    }
}
