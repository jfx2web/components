package javafx.scene.control.cell;

import javafx.scene.control.TableColumn;
import jfx2web.CellValues;

import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/**
 * A column's value read from the row's item by name, as in JavaFX: {@code nameProperty()}, or else {@code getName()} or
 * {@code isName()}. The classes of the app keep these methods for reflection in the compiled page ({@link CellValueReflection}).
 */
public class PropertyValueFactory<S, T> implements Callback<TableColumn.CellDataFeatures<S, T>, ObservableValue<T>> {
    private final String property;

    public PropertyValueFactory(String property) { this.property = property; }

    public final String getProperty() { return property; }

    @Override
    public ObservableValue<T> call(TableColumn.CellDataFeatures<S, T> features) { return CellValues.read(features.getValue(), property); }
}
