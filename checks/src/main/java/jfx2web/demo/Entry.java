package jfx2web.demo;

import javafx.beans.property.*;

/** A row of the table and tree table of the more demo. */
public final class Entry {
    final StringProperty name = new SimpleStringProperty(this, "name");
    final ObjectProperty<Integer> size = new SimpleObjectProperty<>(this, "size");
    final BooleanProperty done = new SimpleBooleanProperty(this, "done");
    final StringProperty note = new SimpleStringProperty(this, "note");

    Entry(String name, int size, String note) {
        this.name.set(name);
        this.size.set(size);
        this.note.set(note);
    }

    public StringProperty nameProperty() { return name; }
    public ObjectProperty<Integer> sizeProperty() { return size; }
    public BooleanProperty doneProperty() { return done; }
    public StringProperty noteProperty() { return note; }
}
