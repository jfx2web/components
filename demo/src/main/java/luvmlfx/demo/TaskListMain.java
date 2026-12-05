package luvmlfx.demo;

import java.util.function.Predicate;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import luvmlfx.*;

/** A small task list, written as in JavaFX: add, tick done, remove, filter, count. */
public final class TaskListMain {
    public static void main(String[] args) {
        ObservableList<Task> tasks = FXCollections.observableArrayList(Task::watched);
        tasks.addAll(new Task("Write the hello world"), new Task("Show it in the browser"), new Task("Build the task list"));
        tasks.get(0).setDone(true);

        var title = new TextField();
        title.setPromptText("What needs doing?");
        var add = new Button("Add");
        add.disableProperty().bind(title.textProperty().isEmpty());
        add.setOnAction(e -> {
            tasks.add(new Task(title.getText()));
            title.setText("");
        });
        title.setOnAction(add.getOnAction());

        var filter = new ChoiceBox<>(FXCollections.observableArrayList("All", "Open", "Done"));
        filter.setValue("All");
        var shown = new FilteredList<>(tasks);
        shown.predicateProperty().bind(Bindings.createObjectBinding(() -> showing(filter.getValue()), filter.valueProperty()));

        var list = new ListView<>(shown);
        list.setCellFactory(lv -> new TaskCell(tasks));

        var open = new FilteredList<>(tasks, t -> !t.isDone());
        var count = new Label();
        count.getStyleClass().add("count");
        count.textProperty().bind(Bindings.size(open).asString("%d open"));

        Live.mount("app", new VBox(12, new HBox(8, title, add, filter), list, count));
    }

    static Predicate<Task> showing(String choice) {
        return switch (choice) {
            case "Open" -> t -> !t.isDone();
            case "Done" -> Task::isDone;
            default -> t -> true;
        };
    }
}
