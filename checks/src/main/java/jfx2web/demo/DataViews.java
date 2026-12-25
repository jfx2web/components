package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import jfx2web.*;

/** The pieces of the data demo. */
final class DataViews {
    private DataViews() {}

    static final String[] CITIES = {"Nairobi", "Bidadi", "Bissau", "Quito", "Oslo"};

    static <N extends Node> N named(String id, N node) {
        node.setId(id);
        return node;
    }

    static Button button(String id, Runnable action) {
        var b = named(id, new Button(id));
        b.setOnAction(e -> action.run());
        return b;
    }

    static ObservableList<Person> people(int count) {
        var people = new Person[count];
        for (var i = 0; i < count; i++) people[i] = new Person("Person " + (100000 + i), 20 + i * 7 % 50, CITIES[i % CITIES.length]);
        return FXCollections.observableArrayList(people);
    }

    static TableView<Person> table(ObservableList<Person> items) {
        var table = new TableView<>(items);
        var name = new TableColumn<Person, String>("Name");
        name.setCellValueFactory(d -> d.getValue().nameProperty());
        name.setPrefWidth(160);
        var age = new TableColumn<Person, Integer>("Age");
        age.setCellValueFactory(d -> d.getValue().ageProperty());
        age.setPrefWidth(60);
        var city = new TableColumn<Person, String>("City");
        city.setMinWidth(80);
        city.setCellValueFactory(d -> d.getValue().cityProperty());
        city.setCellFactory(c -> new CityCell());
        table.getColumns().addAll(name, age, city);
        return table;
    }

    /** A table over a SortedList bound to its comparator, as a JavaFX app does it. */
    static TableView<Person> sortedTable(ObservableList<Person> people) {
        var sorted = new SortedList<>(people);
        var table = table(sorted);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        return table;
    }

    static TreeItem<String> branch(String value, int leaves, boolean open) {
        var item = new TreeItem<>(value);
        var children = new java.util.ArrayList<TreeItem<String>>();
        for (var i = 1; i <= leaves; i++) children.add(new TreeItem<>(value + " leaf " + i));
        item.getChildren().addAll(children);
        item.setExpanded(open);
        return item;
    }

    static Label state(String id, MultipleSelectionModel<?> selection, java.util.function.Function<Object, String> show) {
        var label = named(id, new Label());
        label.textProperty().bind(Bindings.createStringBinding(() -> {
            var item = selection.getSelectedItem();
            return selection.getSelectedIndex() + " " + (item == null ? "none" : show.apply(item)) + " " + selection.getSelectedItems().size();
        }, selection.selectedItemProperty(), selection.selectedIndexProperty(), selection.getSelectedItems()));
        return label;
    }
}
