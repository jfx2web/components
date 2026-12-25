package javafx.scene.control.cell;

import javafx.scene.control.TreeTableColumn;
import jfx2web.CellValues;

import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/** {@link PropertyValueFactory} for a tree table: the property of the tree item's value. */
public class TreeItemPropertyValueFactory<S, T> implements Callback<TreeTableColumn.CellDataFeatures<S, T>, ObservableValue<T>> {
    private final String property;

    public TreeItemPropertyValueFactory(String property) { this.property = property; }

    public final String getProperty() { return property; }

    @Override
    public ObservableValue<T> call(TreeTableColumn.CellDataFeatures<S, T> features) {
        var item = features.getValue();
        return item == null ? null : CellValues.read(item.getValue(), property);
    }
}
