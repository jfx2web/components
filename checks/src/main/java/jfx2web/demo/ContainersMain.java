package jfx2web.demo;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import jfx2web.Live;

import jfx2web.*;

/** Every layout container once, with ids for the browser check. */
public final class ContainersMain {
    private ContainersMain() {}

    public static void main(String[] args) {
        var status = id(new Label("ready"), "status");

        var border = id(new BorderPane(), "border");
        border.setPrefSize(600, 200);
        border.setTop(id(new HBox(new Label("top")), "b-top"));
        border.setBottom(id(new HBox(new Label("bottom")), "b-bottom"));
        var left = id(new VBox(new Label("left")), "b-left");
        left.setPrefWidth(80);
        border.setLeft(left);
        var right = id(new Label("right"), "b-right");
        border.setRight(right);
        border.setCenter(id(new StackPane(new Label("center")), "b-center"));

        var grid = id(new GridPane(), "grid");
        grid.setPrefWidth(400);
        grid.setHgap(10);
        grid.setVgap(5);
        grid.setPadding(new Insets(8));
        var name = id(new TextField(), "g-field");
        GridPane.setHgrow(name, Priority.ALWAYS);
        var ok = id(new Button("OK"), "g-ok");
        GridPane.setHalignment(ok, HPos.RIGHT);
        grid.add(id(new Label("Name"), "g-name"), 0, 0);
        grid.add(name, 1, 0);
        grid.add(ok, 1, 1);
        grid.add(id(new HBox(new Label("spans both")), "g-span"), 0, 2, 2, 1);

        var stack = id(new StackPane(), "stack");
        stack.setPrefSize(200, 100);
        var corner = id(new Label("corner"), "s-corner");
        StackPane.setAlignment(corner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(corner, new Insets(4));
        stack.getChildren().addAll(id(new Button("middle"), "s-middle"), corner);

        var flow = id(new FlowPane(5, 5), "flow");
        flow.setMaxWidth(200);
        for (var i = 1; i <= 6; i++) {
            var button = id(new Button("item " + i), "f" + i);
            button.setMinWidth(70);
            flow.getChildren().add(button);
        }

        var tile = id(new TilePane(4, 4), "tile");
        tile.setPrefColumns(3);
        var i = 0;
        for (var word : new String[]{"a", "a much longer word", "bb", "c", "dd"}) tile.getChildren().add(id(new Label(word), "t" + i++));

        var anchor = id(new AnchorPane(), "anchor");
        anchor.setPrefSize(300, 100);
        var across = id(new TextField(), "a-across");
        AnchorPane.setTopAnchor(across, 10.0);
        AnchorPane.setLeftAnchor(across, 10.0);
        AnchorPane.setRightAnchor(across, 20.0);
        var low = id(new Button("low right"), "a-low");
        AnchorPane.setBottomAnchor(low, 5.0);
        AnchorPane.setRightAnchor(low, 5.0);
        anchor.getChildren().addAll(across, low);

        var lines = new VBox();
        for (var n = 1; n <= 30; n++) lines.getChildren().add(new Label("line " + n));
        var scroll = id(new ScrollPane(id(lines, "scroll-content")), "scroll");
        scroll.setFitToWidth(true);
        scroll.setPrefSize(200, 100);

        var split = id(new SplitPane(id(new VBox(new Label("one")), "p1"), id(new VBox(new Label("two")), "p2")), "split");
        split.setPrefSize(600, 100);

        var tabs = id(new TabPane(), "tabs");
        tabs.setPrefSize(600, 150);
        var first = new Tab("First", id(new TextField(), "tab-field"));
        var second = new Tab("Second", id(new VBox(new Label("second content")), "tab-second"));
        second.setOnClosed(e -> status.setText("closed Second"));
        var locked = new Tab("Locked", new Label("never"));
        locked.setDisable(true);
        var third = new Tab("Third", id(new Label("third content"), "tab-third"));
        tabs.getTabs().addAll(first, second, locked, third);
        tabs.getSelectionModel().selectedItemProperty().addListener((o, was, now) -> status.setText("tab " + (now == null ? "none" : now.getText())));

        var titled = id(new TitledPane("Details", id(new Label("inside"), "titled-content")), "titled");

        var accordion = id(new Accordion(id(new TitledPane("Alpha", new Label("alpha body")), "acc1"),
            id(new TitledPane("Beta", new Label("beta body")), "acc2"), id(new TitledPane("Gamma", new Label("gamma body")), "acc3")), "accordion");

        var change = id(new Button("change"), "change");
        var bar = id(new ToolBar(change, status), "bar");
        change.setOnAction(e -> {
            GridPane.setConstraints(ok, 0, 1);
            border.setLeft(null);
            split.getItems().add(id(new VBox(new Label("three")), "p3"));
            tile.setPrefTileWidth(150);
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
            status.setText("changed");
        });

        var page = new VBox(8, bar, border, grid, stack, flow, tile, anchor, scroll, split, tabs, titled, accordion);
        page.getStyleClass().add("page");
        page.setPrefWidth(600);
        Live.mount("app", page);
    }

    private static <N extends Node> N id(N node, String id) {
        node.setId(id);
        return node;
    }
}
