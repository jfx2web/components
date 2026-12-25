package app;

import java.util.List;
import javafx.application.Application;
import javafx.application.ConditionalFeature;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.*;

/** What JavaFX's own tutorials and most apps write, in their words: it has to compile and to work. The page is tutorial.html. */
public class Tutorial extends Application {
    public static class Person {
        final SimpleStringProperty first, last;
        Person(String first, String last) { this.first = new SimpleStringProperty(first); this.last = new SimpleStringProperty(last); }
        public void setLast(String value) { last.set(value); }
    }

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        var out = new Label("-");
        out.setId("out");
        var table = new TableView<Person>(FXCollections.observableArrayList(new Person("Ada", "Lovelace"), new Person("Alan", "Turing")));
        table.setId("table");
        table.setEditable(true);
        table.setPrefHeight(120);
        TableColumn<Person, String> first = new TableColumn<>("First"), last = new TableColumn<>("Last");
        first.setCellValueFactory(p -> p.getValue().first);
        last.setCellValueFactory(p -> p.getValue().last);
        last.setCellFactory(TextFieldTableCell.forTableColumn());
        last.setSortType(TableColumn.SortType.DESCENDING);
        last.setOnEditCommit(new EventHandler<CellEditEvent<Person, String>>() {
            @Override public void handle(CellEditEvent<Person, String> t) {
                t.getTableView().getItems().get(t.getTablePosition().getRow()).setLast(t.getNewValue());
                out.setText("row " + t.getTablePosition().getRow() + " column " + t.getTablePosition().getColumn() + " " + t.getOldValue() + " to " + t.getNewValue());
            }
        });
        table.getColumns().addAll(List.of(first, last));

        var combo = new ComboBox<String>(FXCollections.observableArrayList("Red", "Green"));
        combo.setId("combo");
        ComboBoxBase<String> base = combo;
        base.setOnAction(e -> out.setText("base " + base.getValue()));
        SelectionModel<String> model = combo.getSelectionModel();

        var menu = new ContextMenu(new MenuItem("Copy"), new SeparatorMenuItem(), new CustomMenuItem(new CheckBox("Stay"), false));
        menu.setOnShown(e -> out.setText("shown " + (e.getSource() == menu) + " " + (((Window) menu).isShowing()) + " " + Window.getWindows().size()));
        var area = new Label("Right click here");
        area.setId("area");
        area.setOnContextMenuRequested(e -> menu.show(area, e.getScreenX(), e.getScreenY()));

        var pick = new Button("Second");
        pick.setId("second");
        pick.setOnAction(e -> model.select(1));
        var child = new Button("Window");
        child.setId("child");
        child.setOnAction(e -> {
            var close = new Button("Close me");
            close.setId("close");
            close.setOnAction(x -> ((Stage) close.getScene().getWindow()).close());
            var window = new Stage();
            window.initOwner(stage);
            window.initModality(Modality.WINDOW_MODAL);
            window.setOnHidden(x -> out.setText("closed, owner " + (window.getOwner() == stage)));
            window.setScene(new Scene(new StackPane(close), 200, 100));
            window.show();
        });
        var ask = new Button("Ask");
        ask.setId("ask");
        ask.setOnAction(e -> {
            var alert = new Alert(Alert.AlertType.CONFIRMATION, "Really?");
            alert.initOwner(stage);
            out.setText("asking");
            var answer = alert.showAndWait();
            out.setText("answer " + (answer.isPresent() && answer.get() == ButtonType.OK));
        });
        var wait = new Button("Wait");
        wait.setId("wait");
        wait.setOnAction(e -> {
            var window = new Stage(StageStyle.UTILITY);
            var done = new Button("Done");
            done.setId("done");
            done.setOnAction(x -> window.close());
            window.setScene(new Scene(new StackPane(done), 120, 60));
            window.setMinWidth(260);
            window.setMinHeight(140);
            window.showAndWait();
            out.setText("waited");
        });
        area.setBackground(new Background(new BackgroundFill(Color.GOLD, new CornerRadii(6), new Insets(2)), new BackgroundFill(Color.web("#fffbe6"), new CornerRadii(5), new Insets(4))));
        area.setBorder(new Border(new BorderStroke(Color.TEAL, BorderStrokeStyle.DASHED, new CornerRadii(6), new BorderWidths(2))));
        area.setPadding(new Insets(10));
        var screen = Screen.getPrimary().getVisualBounds();
        var facts = new Label(getParameters().getNamed().get("mode") + " " + getParameters().getUnnamed() + " " + (screen.getWidth() > 0) + " " + Platform.isSupported(ConditionalFeature.SCENE3D) + " " + (getHostServices() != null));
        facts.setId("facts");
        var width = new Label();
        width.setId("width");
        width.textProperty().bind(stage.widthProperty().asString("%.0f wide"));
        var quit = new Button("Quit");
        quit.setId("quit");
        quit.setOnAction(e -> Platform.exit());
        stage.setMinWidth(300);
        stage.setFullScreenExitHint("");
        stage.setTitle("Tutorial");
        stage.setScene(new Scene(new VBox(8, out, table, new HBox(8, combo, pick, child, ask, wait, quit), area, facts, width), 420, 300));
        stage.getScene().setCursor(Cursor.CROSSHAIR);
        stage.show();
    }

    @Override public void stop() { System.out.println("stopped"); }
}
