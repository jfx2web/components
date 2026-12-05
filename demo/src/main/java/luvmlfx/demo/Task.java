package luvmlfx.demo;

import javafx.beans.Observable;
import javafx.beans.property.*;

/** A task, with JavaFX properties as a JavaFX app would write it. */
public final class Task {
    final StringProperty title = new SimpleStringProperty(this, "title");
    final BooleanProperty done = new SimpleBooleanProperty(this, "done");
    final ObjectProperty<String> priority = new SimpleObjectProperty<>(this, "priority", "Normal");
    final StringProperty notes = new SimpleStringProperty(this, "notes", "");

    public Task(String title) { this.title.set(title); }

    public StringProperty titleProperty() { return title; }
    public String getTitle() { return title.get(); }
    public BooleanProperty doneProperty() { return done; }
    public boolean isDone() { return done.get(); }
    public void setDone(boolean value) { done.set(value); }
    public ObjectProperty<String> priorityProperty() { return priority; }
    public StringProperty notesProperty() { return notes; }

    /** What a list of tasks watches inside each task, so filters see a task ticked done. */
    static Observable[] watched(Task t) { return new Observable[] {t.done, t.title}; }
}
