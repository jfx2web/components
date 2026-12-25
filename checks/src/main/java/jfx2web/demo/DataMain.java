package jfx2web.demo;

import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jfx2web.Live;
import jfx2web.Theme;

import static jfx2web.demo.DataViews.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import jfx2web.*;

/** The data controls: a list of 100,000 items, a short list with multiple selection, sorted and plain tables, a tree. */
public final class DataMain {
    public static void main(String[] args) {
        Theme.modena();
        var holder = named("holder", new VBox());
        var words = FXCollections.<String>observableArrayList();
        var big = named("big", new ListView<>(words));
        big.setPrefSize(240, 200);
        var open = button("open", () -> {
            var items = new String[100_000];
            for (var i = 0; i < items.length; i++) items[i] = "Item " + i;
            words.setAll(items);
            holder.getChildren().setAll(big);
        });
        var edits = new HBox(4, open, button("add", () -> words.add(0, "Added")), button("remove", () -> words.remove(0)),
            button("reverse", () -> FXCollections.reverse(words)), button("replace", () -> words.set(words.size() - 1, "Replaced")),
            button("end", () -> big.getSelectionModel().selectLast()));
        var bigState = state("big-state", big.getSelectionModel(), String::valueOf);

        ObservableList<String> few = FXCollections.observableArrayList();
        for (var i = 1; i <= 60; i++) few.add("Few " + i);
        var short_ = named("few", new ListView<>(few));
        short_.setPrefWidth(160);
        short_.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        var fewState = state("few-state", short_.getSelectionModel(), String::valueOf);

        var people = people(10_000);
        var table = named("people", sortedTable(people));
        table.setPrefSize(360, 250);
        var tableState = state("table-state", table.getSelectionModel(), p -> ((Person) p).nameProperty().get());
        var changes = new HBox(4, button("oldest", () -> people.add(new Person("Zed", 99, "Oslo"))),
            button("rename", () -> people.get(0).nameProperty().set("Renamed")), button("drop", () -> people.remove(table.getSelectionModel().getSelectedItem())));

        var plain = people(4);
        var small = named("small", table(plain));
        var emptying = new HBox(4, button("clear", plain::clear), button("refill", () -> plain.addAll(people(2))));

        var root = new TreeItem<>("Root");
        root.setExpanded(true);
        root.getChildren().add(branch("Alpha", 3, true));
        root.getChildren().add(branch("Beta", 2, false));
        root.getChildren().add(branch("Huge", 20_000, false));
        var tree = named("tree", new TreeView<>(root));
        tree.setPrefSize(240, 220);
        var treeState = state("tree-state", tree.getSelectionModel(), i -> String.valueOf(((TreeItem<?>) i).getValue()));
        var shape = new HBox(4, button("grow", () -> root.getChildren().get(1).getChildren().add(new TreeItem<>("Grown"))),
            button("rootless", () -> tree.setShowRoot(!tree.isShowRoot())));

        Live.mount("app", new HBox(12, new VBox(4, edits, holder, bigState, short_, fewState),
            new VBox(4, changes, table, tableState, emptying, small), new VBox(4, shape, tree, treeState)));
    }
}
