package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.CheckBoxTreeTableCell;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.control.cell.TextFieldTreeTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static jfx2web.demo.DataViews.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.converter.IntegerStringConverter;
import jfx2web.*;

/** The tree table, the editable table and the editable list of the more demo. */
final class MoreViews {
    private MoreViews() {}

    static Node treeTable() {
        var root = item("Project", 0, true);
        var src = item("src", 2, true);
        src.getChildren().addAll(item("Main.java", 40, false), item("Util.java", 12, false));
        var docs = item("docs", 1, false);
        docs.getChildren().add(item("readme.txt", 3, false));
        var big = item("big", 5000, false);
        var many = new java.util.ArrayList<TreeItem<Entry>>();
        for (var i = 0; i < 5000; i++) many.add(item("file " + (10000 + i), i, false));
        big.getChildren().addAll(many);
        docs.setGraphic(named("docs-graphic", new Label("*")));
        root.getChildren().addAll(src, docs, big);

        var tree = named("files", new TreeTableView<>(root));
        tree.setPrefSize(420, 230);
        tree.setEditable(true);
        var name = new TreeTableColumn<Entry, String>("Name");
        name.setCellValueFactory(d -> d.getValue().getValue().nameProperty());
        name.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());
        name.setPrefWidth(200);
        var size = new TreeTableColumn<Entry, Integer>("Size");
        size.setCellValueFactory(d -> d.getValue().getValue().sizeProperty());
        size.setPrefWidth(70);
        var done = new TreeTableColumn<Entry, Boolean>("Done");
        done.setCellValueFactory(d -> d.getValue().getValue().doneProperty());
        done.setCellFactory(CheckBoxTreeTableCell.forTreeTableColumn(done));
        done.setPrefWidth(60);
        tree.getColumns().addAll(name, size, done);
        var state = state("files-state", tree.getSelectionModel(), i -> ((TreeItem<Entry>) i).getValue().nameProperty().get());
        var model = named("files-model", new Label());
        model.textProperty().bind(src.getChildren().get(0).getValue().nameProperty().concat(" ").concat(src.getChildren().get(0).getValue().doneProperty()));
        var other = button("tree-second", () -> tree.setTreeColumn(tree.getTreeColumn() == null ? size : null));
        return new VBox(4, tree, state, model, other);
    }

    static TreeItem<Entry> item(String name, int size, boolean open) {
        var item = new TreeItem<>(new Entry(name, size, ""));
        item.setExpanded(open);
        return item;
    }

    static Node table() {
        var entries = FXCollections.observableArrayList(new Entry("Asha", 31, "a rather long note that asks for room"), new Entry("Ben", 25, "short"),
            new Entry("Chen", 47, "x"));
        var table = named("edit", new TableView<>(entries));
        table.setPrefSize(400, 150);
        var log = named("log", new Label());
        var name = column("Name", 120);
        name.setCellFactory(TextFieldTableCell.forTableColumn());
        var was = name.getOnEditCommit();
        name.setOnEditCommit(e -> {
            log.setText("commit " + e.getTablePosition().getRow() + " " + e.getOldValue() + " " + e.getNewValue());
            was.handle(e);
        });
        name.setOnEditStart(e -> log.setText("start " + e.getTablePosition().getRow() + " " + e.getOldValue()));
        name.setOnEditCancel(e -> log.setText("cancel " + e.getTablePosition().getRow()));
        var size = new TableColumn<Entry, Integer>("Age");
        size.setCellValueFactory(d -> d.getValue().sizeProperty());
        size.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        size.setPrefWidth(60);
        var done = new TableColumn<Entry, Boolean>("Done");
        done.setCellValueFactory(d -> d.getValue().doneProperty());
        done.setCellFactory(CheckBoxTableCell.forTableColumn(done));
        done.setPrefWidth(50);
        var note = new TableColumn<Entry, String>("Note");
        note.setCellValueFactory(d -> d.getValue().noteProperty());
        table.getColumns().addAll(name, size, done, note);
        var model = named("model", new Label());
        var first = entries.get(0);
        model.textProperty().bind(first.nameProperty().concat(" ").concat(first.sizeProperty().asString()).concat(" ").concat(first.doneProperty()));
        var buttons = new HBox(4, button("editable", () -> table.setEditable(!table.isEditable())), button("hide-age", () -> size.setVisible(!size.isVisible())),
            button("constrained", () -> table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY)),
            button("wider", () -> table.setPrefSize(500, 150)), button("toggle-done", () -> first.doneProperty().set(!first.doneProperty().get())),
            button("edit-api", () -> table.edit(2, name)));
        return new VBox(4, buttons, table, log, model);
    }

    private static TableColumn<Entry, String> column(String title, double width) {
        var column = new TableColumn<Entry, String>(title);
        column.setCellValueFactory(d -> d.getValue().nameProperty());
        column.setPrefWidth(width);
        return column;
    }

    static Node list() {
        ObservableList<String> names = FXCollections.observableArrayList("Red", "Green", "Blue");
        var list = named("names", new ListView<>(names));
        list.setPrefSize(160, 110);
        list.setEditable(true);
        list.setCellFactory(TextFieldListCell.forListView());
        list.setPlaceholder(new Label("Nothing here"));
        var model = named("names-model", new Label());
        model.textProperty().bind(javafx.beans.binding.Bindings.createStringBinding(() -> String.join(",", names), names));
        return new VBox(4, list, model, new HBox(4, button("clear-list", names::clear), button("refill-list", () -> names.addAll("One", "Two"))));
    }
}
