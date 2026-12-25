package jfx2web.demo;

import javafx.scene.control.TableCell;

import javafx.scene.control.TableCell;

/** A cell factory's cell: the city in capitals, unset when empty as a reused cell must. */
final class CityCell extends TableCell<Person, String> {
    @Override
    protected void updateItem(String city, boolean empty) {
        super.updateItem(city, empty);
        setText(empty || city == null ? "" : city.toUpperCase());
    }
}
