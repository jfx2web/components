package lookcheck;

import java.util.function.BiConsumer;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;

/** Tree table, constrained columns and controls in cells; luvmlfx's demo builds the same. */
interface TableSpecimens {

    static TreeTableView<String[]> treeTable() {
        var root = item("Root", "5", true);
        var open = item("Open", "2", true);
        open.getChildren().add(item("Leaf 1", "10", false));
        open.getChildren().add(item("Leaf 2", "20", false));
        var closed = item("Closed", "1", false);
        closed.getChildren().add(item("Hidden", "0", false));
        root.getChildren().add(open);
        root.getChildren().add(closed);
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

    @SuppressWarnings("unchecked")
    static void add(BiConsumer<String, Node> add) {
        var tree = treeTable();
        tree.getSelectionModel().select(2);
        add.accept("tree-table-view", tree);
        var focused = treeTable();
        focused.getSelectionModel().select(2);
        focused.getFocusModel().focus(1);
        add.accept("tree-table-view-focused", Specimens.forced(focused, "focused"));

        var constrained = DataSpecimens.table();
        constrained.setPrefSize(300, 130);
        constrained.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        constrained.getSelectionModel().select(2);
        add.accept("table-view-constrained", constrained);

        var check = DataSpecimens.table();
        var done = new TableColumn<String[], Boolean>("On");
        done.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue()[0].length() == 3));
        done.setCellFactory(CheckBoxTableCell.forTableColumn(done));
        done.setPrefWidth(28);
        check.getColumns().add(done);
        check.getSelectionModel().select(2);
        check.setEditable(true);
        add.accept("table-view-check", check);

        var editing = DataSpecimens.table();
        editing.setPrefSize(200, 130);
        var name = (TableColumn<String[], String>) editing.getColumns().get(0);
        name.setCellFactory(TextFieldTableCell.forTableColumn());
        editing.setEditable(true);
        editing.edit(2, name);
        add.accept("table-view-editing", editing);
    }
}
