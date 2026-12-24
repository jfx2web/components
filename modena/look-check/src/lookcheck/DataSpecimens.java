package lookcheck;

import java.util.function.BiConsumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.*;

/** The table and tree view specimens. */
interface DataSpecimens {

    static TableView<String[]> table() {
        var table = new TableView<>(FXCollections.<String[]>observableArrayList(new String[] {"Asha", "Nairobi"}, new String[] {"Ben", "Bidadi"},
            new String[] {"Chen", "Bissau"}, new String[] {"Dana", "Quito"}));
        for (var i = 0; i < 2; i++) {
            var at = i;
            var column = new TableColumn<String[], String>(i == 0 ? "Name" : "City");
            column.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[at]));
            column.setPrefWidth(i == 0 ? 100 : 70);
            table.getColumns().add(column);
        }
        table.setPrefSize(200, 122);
        return table;
    }

    static TreeItem<String> item(String value, boolean open, String... leaves) {
        var item = new TreeItem<>(value);
        for (var leaf : leaves) item.getChildren().add(new TreeItem<>(leaf));
        item.setExpanded(open);
        return item;
    }

    static TreeView<String> tree() {
        var root = item("Root", true);
        root.getChildren().add(item("Open", true, "Leaf 1", "Leaf 2"));
        root.getChildren().add(item("Closed", false, "Hidden"));
        var tree = new TreeView<>(root);
        tree.setPrefSize(160, 130);
        return tree;
    }

    static void add(BiConsumer<String, Node> add) {
        var table = table();
        table.getSelectionModel().select(2);
        add.accept("table-view", table);
        var focused = table();
        focused.getSelectionModel().select(2);
        focused.getFocusModel().focus(1);
        add.accept("table-view-focused", Specimens.forced(focused, "focused"));
        var sorted = table();
        sorted.getSortOrder().add(sorted.getColumns().get(0));
        add.accept("table-view-sorted", sorted);
        var tree = tree();
        tree.getSelectionModel().select(2);
        add.accept("tree-view", tree);
        var treeFocused = tree();
        treeFocused.getSelectionModel().select(2);
        treeFocused.getFocusModel().focus(1);
        add.accept("tree-view-focused", Specimens.forced(treeFocused, "focused"));
        TableSpecimens.add(add);
    }
}
