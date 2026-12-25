package jfx2web.demo;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.VBox;

import static jfx2web.demo.DataViews.*;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import jfx2web.*;

/** The tables that look-check draws with JavaFX, built as there, so that their HTML is what luvsfx is checked against. */
final class MoreSpecimens {
    private MoreSpecimens() {}

    static void show(VBox holder) {
        var editing = table(false, false);
        var check = table(true, false);
        var constrained = table(false, true);
        constrained.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        constrained.getSelectionModel().select(2);
        var tree = treeTable();
        tree.getSelectionModel().select(2);
        holder.getChildren().setAll(named("spec-tree", tree), named("spec-constrained", constrained), named("spec-check", check), named("spec-editing", editing));
        editing.edit(2, (TableColumn<String[], ?>) editing.getColumns().get(0));
    }

    private static TableView<String[]> table(boolean check, boolean constrained) {
        var table = new TableView<>(FXCollections.<String[]>observableArrayList(new String[] {"Asha", "Nairobi"}, new String[] {"Ben", "Bidadi"},
            new String[] {"Chen", "Bissau"}, new String[] {"Dana", "Quito"}));
        for (var i = 0; i < 2; i++) {
            var at = i;
            var column = new TableColumn<String[], String>(i == 0 ? "Name" : "City");
            column.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[at]));
            column.setPrefWidth(i == 0 ? 100 : 70);
            if (i == 0 && !check) column.setCellFactory(TextFieldTableCell.forTableColumn());
            table.getColumns().add(column);
        }
        if (check) {
            var done = new TableColumn<String[], Boolean>("On");
            done.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue()[0].length() == 3));
            done.setCellFactory(CheckBoxTableCell.forTableColumn(done));
            done.setPrefWidth(28);
            table.getColumns().add(done);
            table.getSelectionModel().select(2);
        }
        table.setEditable(true);
        table.setPrefSize(constrained ? 300 : 200, check ? 122 : 130);
        return table;
    }

    private static TreeTableView<String[]> treeTable() {
        var root = item("Root", "5", true);
        var open = item("Open", "2", true);
        open.getChildren().addAll(item("Leaf 1", "10", false), item("Leaf 2", "20", false));
        var closed = item("Closed", "1", false);
        closed.getChildren().add(item("Hidden", "0", false));
        root.getChildren().addAll(open, closed);
        var tree = new TreeTableView<>(root);
        for (var i = 0; i < 2; i++) {
            var at = i;
            var column = new TreeTableColumn<String[], String>(i == 0 ? "Name" : "Size");
            column.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()[at]));
            column.setPrefWidth(i == 0 ? 120 : 60);
            tree.getColumns().add(column);
        }
        tree.setPrefSize(200, 150);
        return tree;
    }

    private static TreeItem<String[]> item(String name, String size, boolean open) {
        var item = new TreeItem<>(new String[] {name, size});
        item.setExpanded(open);
        return item;
    }
}
