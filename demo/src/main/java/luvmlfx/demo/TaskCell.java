package luvmlfx.demo;

import javafx.collections.ObservableList;
import luvmlfx.*;

/** One task row: a checkbox bound to the task, its title, and a button that removes it. */
final class TaskCell extends ListCell<Task> {
    final ObservableList<Task> tasks;

    TaskCell(ObservableList<Task> tasks) { this.tasks = tasks; }

    @Override
    protected void updateItem(Task task, boolean empty) {
        super.updateItem(task, empty);
        if (empty || task == null) {
            setGraphic(null);
            return;
        }
        var box = new CheckBox();
        box.selectedProperty().bindBidirectional(task.doneProperty());
        var name = new Label();
        name.getStyleClass().add("title");
        name.textProperty().bind(task.titleProperty());
        var remove = new Button("×");
        remove.getStyleClass().add("remove");
        remove.setOnAction(e -> tasks.remove(task));
        var row = new HBox(8, box, name, remove);
        row.setAlignment(Pos.CENTER_LEFT);
        setGraphic(row);
        task.doneProperty().subscribe(done -> {
            if (done) getStyleClass().add("done");
            else getStyleClass().remove("done");
        });
    }
}
