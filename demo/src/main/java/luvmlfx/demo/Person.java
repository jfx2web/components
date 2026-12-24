package luvmlfx.demo;

import javafx.beans.property.*;

/** A row of the table demo, with JavaFX properties. */
public final class Person {
    final StringProperty name = new SimpleStringProperty(this, "name");
    final ObjectProperty<Integer> age = new SimpleObjectProperty<>(this, "age");
    final StringProperty city = new SimpleStringProperty(this, "city");

    Person(String name, int age, String city) {
        this.name.set(name);
        this.age.set(age);
        this.city.set(city);
    }

    public StringProperty nameProperty() { return name; }
    public ObjectProperty<Integer> ageProperty() { return age; }
    public StringProperty cityProperty() { return city; }
}
