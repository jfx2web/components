package jfx2web.demo;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Reflection;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import jfx2web.Theme;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.util.Duration;
import jfx2web.*;

/** JavaFX's smaller rules of layout, cells, styles and animation, each in a box of its own: what Ensemble's samples rely on. */
public final class RulesMain extends Application {
    private int ticks;

    public static void main(String[] args) { launch(RulesMain::new, args); }

    @Override
    public void start(Stage stage) {
        Theme.modena();
        stage.setScene(new Scene(new FlowPane(10, 10, sizes(), tracks(), layers(), views(), styles(), endless()), 1000, 800));
        stage.show();
    }

    private static <N extends Node> N named(String id, N node) {
        node.setId(id);
        return node;
    }

    private static Region box(Pane pane, double width, double height) {
        pane.setPrefSize(width, height);
        return pane;
    }

    private static Node sizes() {
        var bounded = named("bounded", new Region());
        bounded.setMaxSize(150, 60);
        var empty = named("empty", new Pane(named("tiles", new TilePane(new Label("one"), new Label("two")))));
        empty.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        empty.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        var low = named("low", new Button("Low"));
        low.setPrefSize(100, 5);
        return new VBox(4, box(new StackPane(bounded), 200, 100), box(new StackPane(empty), 200, 60), low);
    }

    private static Node tracks() {
        var rows = named("rows", new GridPane());
        for (var i = 0; i < 2; i++) {
            var half = new RowConstraints();
            half.setPercentHeight(50);
            rows.getRowConstraints().add(half);
        }
        rows.add(new Label("low"), 0, 0);
        rows.add(new Rectangle(20, 50), 0, 1);
        var field = named("field", new TextField());
        GridPane.setMargin(field, new Insets(0, 10, 0, 10));
        var wide = new ColumnConstraints();
        wide.setPercentWidth(100);
        var column = new GridPane();
        column.getColumnConstraints().add(wide);
        column.add(field, 0, 0);
        return new VBox(4, rows, box(column, 300, 40));
    }

    private static Node layers() {
        var lit = new Rectangle(40, 40, Color.RED);
        lit.setEffect(new GaussianBlur(1));
        var clipped = new Rectangle(-50, 0, 200, 40);
        clipped.setClip(new Rectangle(0, 0, 60, 40));
        var mirrored = new Rectangle(30, 40);
        mirrored.setEffect(new Reflection(0, 0.5, 0.5, 0));
        return new HBox(10, named("over", new StackPane(lit, new Rectangle(20, 20, Color.BLUE))), named("cut", new Group(clipped)),
            named("mirror", new Group(mirrored)));
    }

    private static Node views() {
        var list = named("list", new ListView<>(FXCollections.observableArrayList("a", "b", "c")));
        var table = named("table", new TableView<String>());
        table.setItems(null);
        var filled = named("filled", new ListView<String>());
        var later = FXCollections.<String>observableArrayList();
        filled.setItems(later);
        later.add("added later");
        var nodes = named("nodes", new ListView<Node>(FXCollections.observableArrayList(List.of(new Label("a node")))));
        for (var view : new Region[] {list, table, nodes, filled}) view.setPrefSize(120, 150);
        return new HBox(10, list, table, nodes, filled);
    }

    private static Node styles() {
        var graphic = named("graphic", new Button("Press", new Rectangle(30, 30)));
        var bordered = named("bordered", new Label("border"));
        bordered.setStyle("-fx-border-color: black;");
        var thick = named("thick", new Label("border"));
        thick.setStyle("-fx-border-width: 3 1; -fx-border-color: black;");
        var text = named("text", new Text("large"));
        text.setStyle("-fx-font-size: 30; -fx-fill: red;");
        var middle = named("middle", new Label("on top", new Rectangle(40, 40, Color.YELLOW)));
        middle.setContentDisplay(ContentDisplay.CENTER);
        var bar = named("bar", new ScrollBar());
        bar.setPrefWidth(160);
        return new HBox(10, graphic, bordered, thick, text, middle, named("cursor", new Label(Cursor.H_RESIZE.toString())), bar);
    }

    /** An endless animation inside a sequence. */
    private Node endless() {
        var count = named("ticks", new Label("0"));
        var tick = new Timeline(new KeyFrame(Duration.millis(40), e -> count.setText(String.valueOf(++ticks))));
        tick.setCycleCount(Animation.INDEFINITE);
        new SequentialTransition(new PauseTransition(Duration.millis(40)), tick).play();
        return count;
    }
}
